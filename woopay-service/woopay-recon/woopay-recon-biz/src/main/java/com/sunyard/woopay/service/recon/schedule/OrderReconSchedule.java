package com.sunyard.woopay.service.recon.schedule;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.ReconProcessNodeEnum;
import com.sunyard.woopay.common.core.constant.enums.ReconProcessStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.ReconProgressEnum;
import com.sunyard.woopay.common.core.util.DateUtils;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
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
	private ReProcessLogService reProcessLogService;

	@Autowired
	private ReProcessDtlLogService reProcessDtlLogService;

	@Autowired
	private ReOrderDtlLogService reOrderDtlLogService;

	@Autowired
	private OrderReconManager orderReconManager;

	@Autowired
	private MessageNotifyFeign messageNotifyFeign;

	/**
	 * 订单对账任务
	 */
	@XxlJob("orderReconTaskHandler")
	public void orderReconTaskHandler(){
		log.info("====》执行订单对账任务");
		log.info("====》订单对账任务，执行参数：{}", XxlJobHelper.getJobParam());
		// 订单对账日期范围获取
		String billDate = null;
		if(StringUtils.isNotEmpty(XxlJobHelper.getJobParam())){
			String param = XxlJobHelper.getJobParam(); // 获取参数
			// TODO 解析请求参数，参数格式支持时间区间范围
		} else {
			// 账单日期=默认当前系统日期前一日
			billDate = DateUtils.addDate(DateUtils.getDate(), -1, DateUtils.FORMAT_YYYYMMDD);
		}
		// 查询对账进度表
		List<ReProcessLog> reProcessLogList =reProcessLogService.queryGalleryReconData(billDate);
		for(ReProcessLog reProcessLog : reProcessLogList){
			try {
				// 更新对账总进度 执行状态：执行中
				reProcessLog.setProcessNode(ReconProcessNodeEnum.ORDER_RECON.getCode());
				reProcessLog.setReconDate(LocalDate.now());
				reProcessLogService.updateExecStatus(reProcessLog, ReconProcessStatusEnum.EXECING.getCode());

				// 根据进度编号，查询对账进度明细表
				QueryWrapper queryWrapper = new QueryWrapper();
				queryWrapper.eq("process_id",reProcessLog.getProcessId());
				queryWrapper.eq("node_type", ReconProcessNodeEnum.ORDER_RECON.getCode());
				ReProcessDtlLog reProcessDtlLog = reProcessDtlLogService.getOne(queryWrapper);
				// 如果不存在对账进度表，则生成对账进度表 执行状态：执行中
				if(reProcessDtlLog == null){
					// 生成对账进度明细表
					reProcessDtlLog = saveReProcessLog(reProcessLog);
				} else {
					// 跟新滚对账进度明细表
					reProcessDtlLog = updateReProcessLog(reProcessLog, reProcessDtlLog);
				}
				// 异步执行订单对账任务，支持并发处理
				orderReconManager.executeRecon(reProcessLog, reProcessDtlLog);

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

	/**
	 * 更新订单对账节点明细
	 * @param reProcessLog
	 * @param reProcessDtlLog
	 * @return
	 */
	private ReProcessDtlLog updateReProcessLog(ReProcessLog reProcessLog, ReProcessDtlLog reProcessDtlLog){
		// 删除冗余数据
		QueryWrapper queryWrapper2 = new QueryWrapper();
		queryWrapper2.eq("process_id",reProcessLog.getProcessId());
		reOrderDtlLogService.remove(queryWrapper2);
		// 更新对账节点明细
		String retryNum = (Integer.parseInt(reProcessDtlLog.getRetryNum()) + 1) + "";
		reProcessDtlLog.setRetryNum(retryNum);
		reProcessDtlLog.setStatus(ReconProcessStatusEnum.EXECING.getCode());
		reProcessDtlLogService.updateById(reProcessDtlLog);
		// 更新对账进度
		reProcessLog.setProcessStatus(ReconProcessStatusEnum.EXECING.getCode());
		reProcessLogService.updateById(reProcessLog);
		return reProcessDtlLog;
	}
}
