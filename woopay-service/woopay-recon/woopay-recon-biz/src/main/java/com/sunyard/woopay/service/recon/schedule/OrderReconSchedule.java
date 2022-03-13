package com.sunyard.woopay.service.recon.schedule;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.ReconProcessNodeEnum;
import com.sunyard.woopay.common.core.constant.enums.ReconProcessStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.ReconProgressEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.ReProcessDtlLog;
import com.sunyard.woopay.data.entity.ReProcessLog;
import com.sunyard.woopay.service.message.api.feign.MessageNotifyFeign;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.service.recon.manager.OrderReconManager;
import com.sunyard.woopay.service.recon.service.ReOrderDtlLogService;
import com.sunyard.woopay.service.recon.service.ReProcessDtlLogService;
import com.sunyard.woopay.service.recon.service.ReProcessLogService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * User: daoq.c
 * Date:2022/2/28 16:59
 * Description:订单对账服务
 */
@Slf4j
@Service
@AllArgsConstructor
public class OrderReconSchedule {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;
	@Autowired
	private OrderReconManager orderReconManager;
	@Autowired
	private MessageNotifyFeign messageNotifyFeign;
	@Autowired
	private ReProcessLogService reProcessLogService;
	@Autowired
	private ReProcessDtlLogService reProcessDtlLogService;

	/**
	 * 订单对账任务
	 */
	@XxlJob("orderReconTaskHandler")
	public void orderReconTaskHandler(){
		log.info("====》执行订单对账任务");
		log.info("====》订单对账任务，执行参数：{}", XxlJobHelper.getJobParam());

		String reconDate = null;
		if(StringUtils.isNotEmpty(XxlJobHelper.getJobParam())){
			// 获取任务调度器参数
			// TODO 订单对账日期，支持区间范围
			String param = XxlJobHelper.getJobParam();
			// TODO 解析请求参数，参数格式支持时间区间范围
		} else {
			// 默认对账执行日期为当日
			reconDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd"));
//			reconDate = DateUtils.addDate(DateUtils.getDate(), -1, DateUtils.FORMAT_YYYYMMDD);
		}
		// 查询对账进度表
		List<ReProcessLog> reProcessLogList =reProcessLogService.queryGalleryReconData(reconDate);
		for(ReProcessLog reProcessLog : reProcessLogList){
			try {
				log.info("订单对账进度：{}", JSONUtil.toJsonStr(reProcessLog));
				// 更新对账总进度 执行状态：执行中
				reProcessLog.setProcessNode(ReconProcessNodeEnum.ORDER_RECON.getCode());
				reProcessLog.setReconDate(LocalDate.now());
				reProcessLogService.updateExecStatus(reProcessLog, ReconProcessStatusEnum.EXECING.getCode());

				// 根据进度编号，查询对账进度明细表
				QueryWrapper queryWrapper = new QueryWrapper();
				queryWrapper.eq("process_id",reProcessLog.getProcessId());
				queryWrapper.eq("node_type", ReconProcessNodeEnum.ORDER_RECON.getCode());
				ReProcessDtlLog reProcessDtlLog = reProcessDtlLogService.getOne(queryWrapper);
				log.info("订单对账节点明细进度：{}", JSONUtil.toJsonStr(reProcessDtlLog));
				// 如果不存在对账进度表，则生成对账进度表 执行状态：执行中
				if(reProcessDtlLog == null){
					// 生成对账进度明细表
					reProcessDtlLog = saveReProcessLog(reProcessLog);
				}
				// 订单对账节点明细，状态为未执行、失败，可重新发起
				if(StringUtils.equals(reProcessDtlLog.getStatus(), ReconProcessStatusEnum.EXEC_WAIT.getCode())
						|| StringUtils.equals(reProcessDtlLog.getStatus(), ReconProcessStatusEnum.EXEC_FAILD.getCode())){
					// 执行订单对账任务
					orderReconManager.executeRecon(reProcessDtlLog);
					// 订单对账进度
					reProcessLog.setProcessStatus(ReconProcessStatusEnum.EXEC_SUCCESS.getCode());
					reProcessLogService.updateById(reProcessLog);
				} else if(StringUtils.equals(reProcessDtlLog.getStatus(), ReconProcessStatusEnum.EXEC_SUCCESS.getCode())){
					// 订单对账进度
					reProcessLog.setProcessStatus(ReconProcessStatusEnum.EXEC_SUCCESS.getCode());
					reProcessLogService.updateById(reProcessLog);
				}

			} catch (Exception e) {
				log.error("订单对账异常失败！！！", e);
				// TODO 发送异常至消息中心
				MessageNotifyRequestDto messageNotifyRequestDto = null;
				log.info("通知消息中心【异常通知】入参：{}",messageNotifyRequestDto);
				R resultMess = messageNotifyFeign.sendNotify(messageNotifyRequestDto, SecurityConstants.FROM_IN);
				log.info("通知消息中心【异常通知】出参：{}",resultMess);
				//更新对账总进度 执行状态：失败
				reProcessLogService.updateExecStatus(reProcessLog, ReconProcessStatusEnum.EXEC_FAILD.getCode());
			}
		}
	}

	/**
	 * 新增订单对账节点明细
	 * @param reProcessLog
	 * @return
	 */
	private ReProcessDtlLog saveReProcessLog(ReProcessLog reProcessLog){
		ReProcessDtlLog newReProcessDtlLog = new ReProcessDtlLog();
		newReProcessDtlLog.setNodeId(sequence.nextNo());
		newReProcessDtlLog.setProcessId(reProcessLog.getProcessId());
		newReProcessDtlLog.setNodeType(ReconProcessNodeEnum.ORDER_RECON.getCode());
		newReProcessDtlLog.setBillDate(reProcessLog.getBillDate());
		newReProcessDtlLog.setReconDate(LocalDate.now());
		newReProcessDtlLog.setStartTime(LocalDateTime.now());
		newReProcessDtlLog.setRetryNum("0");
		newReProcessDtlLog.setProgress(ReconProgressEnum.ORDER_COMP.getCode());
		newReProcessDtlLog.setStatus(ReconProcessStatusEnum.EXEC_WAIT.getCode());
		reProcessDtlLogService.save(newReProcessDtlLog);
		return newReProcessDtlLog;
	}
}
