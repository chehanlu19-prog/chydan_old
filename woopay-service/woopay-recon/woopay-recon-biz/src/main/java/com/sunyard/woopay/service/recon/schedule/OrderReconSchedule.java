package com.sunyard.woopay.service.recon.schedule;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.enums.ReconProcessNodeEnum;
import com.sunyard.woopay.common.core.constant.enums.ReconProcessStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.ReconProgressEnum;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.ReProcessDtlLog;
import com.sunyard.woopay.data.entity.ReProcessLog;
import com.sunyard.woopay.service.recon.dto.MessageNotifyDto;
import com.sunyard.woopay.service.recon.manager.OrderReconCompare;
import com.sunyard.woopay.service.recon.manager.SendMessageNotify;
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
	private OrderReconCompare orderReconCompare;

	@Autowired
	private ReProcessLogService reProcessLogService;

	@Autowired
	private ReProcessDtlLogService reProcessDtlLogService;

	@Autowired
	private SendMessageNotify sendMessageNotify;

	/**
	 * 订单对账任务
	 */
	@XxlJob("orderReconTaskHandler")
	public void orderReconTaskHandler(){
		log.info("执行订单对账任务");
		String reconDate = null;
		String billDate = null;
		if(StringUtils.isNotEmpty(XxlJobHelper.getJobParam())){
			log.info("订单对账任务，执行参数：{}", XxlJobHelper.getJobParam());
			billDate = XxlJobHelper.getJobParam();
		} else {
			// 默认对账执行日期为当日
			reconDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyy-MM-dd"));
		}
		// 查询对账进度表
		List<ReProcessLog> reProcessLogList =reProcessLogService.queryOrderReconData(reconDate, billDate);
		log.info("查询订单对账进度，size：{}", reProcessLogList.size());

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
					orderReconCompare.executeRecon(reProcessLog, reProcessDtlLog);
				} else if(StringUtils.equals(reProcessDtlLog.getStatus(), ReconProcessStatusEnum.EXEC_SUCCESS.getCode())){
					// 订单对账进度
					reProcessLog.setProcessStatus(ReconProcessStatusEnum.EXEC_SUCCESS.getCode());
					reProcessLogService.updateById(reProcessLog);
				}

			} catch (Exception e) {
				log.error("订单对账异常失败！！！", e);
				String errorCode = null;
				String errorMsg = null;
				if (e instanceof BusinessProcessFailException) {
					errorCode =((BusinessProcessFailException) e).getErrCode();
					errorMsg = ((BusinessProcessFailException) e).getMessage();
				}else{
					errorCode ="RE_ORDER_FAILD";
					errorMsg = e.getMessage();
				}
				//更新对账总进度 执行状态：失败
				reProcessLogService.updateExecStatus(reProcessLog, ReconProcessStatusEnum.EXEC_FAILD.getCode());
				//登记异常差错记录表
				sendMessageNotify.saveExceLog(reProcessLog,errorCode,errorMsg);
				// 发送通知
				sendMessageNotify(reProcessLog);
			}
		}
	}

	/**
	 * 发送消息通知
	 * @param reProcessLog
	 */
	private void sendMessageNotify(ReProcessLog reProcessLog){
		//发送异常至消息中心
		MessageNotifyDto messageNotifyDto = new MessageNotifyDto();
		messageNotifyDto.setEventId("EventId_00012");
		messageNotifyDto.setEventType("2");
		messageNotifyDto.setBillDate(reProcessLog.getBillDate().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
		messageNotifyDto.setReconDate(reProcessLog.getReconDate().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
		messageNotifyDto.setReconNode(ReconProcessNodeEnum.ORDER_RECON.getMsg());
		sendMessageNotify.sendExceToMessage(messageNotifyDto);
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
