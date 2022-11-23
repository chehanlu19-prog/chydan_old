package com.sunyard.woopay.service.recon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.kuye.chydan.service.recon.dto.MessageNotifyDto;
import com.sunyard.woopay.common.core.constant.enums.ReconProcessNodeEnum;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.ReProcessDtlLog;
import com.sunyard.woopay.data.entity.ReProcessLog;
import com.sunyard.woopay.service.recon.manager.SendMessageNotify;
import com.sunyard.woopay.service.recon.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class AccountingStatisticsServiceImpl implements AccountingStatisticsService {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private ReProcessLogService reProcessLogService;

	@Autowired
	private ReProcessDtlLogService reProcessDtlLogService;

	@Autowired
	private ReStatisticsFundService reStatisticsFund;

	@Autowired
	private ReStatisticsMchService reStatisticsMch;

	@Autowired
	private ReStatisticsPlatService reStatisticsPlat;

	@Autowired
	private SendMessageNotify sendMessageNotify;


	@Override
	public void accountStatistics(String billTime,String reconTime) {
		//查询当日对账流程
		QueryWrapper query = new QueryWrapper();
		if(!"".equals(billTime) && billTime != null){
			if(!billTime.matches(reg())){
				throw new BusinessProcessFailException("RE_SYNCDATE_FAILD","时间格式错误");
			} else {
				query.eq("bill_date", billTime);
			}
		} else if(!"".equals(reconTime) && reconTime != null){
			if(!reconTime.matches(reg())){
				throw new BusinessProcessFailException("RE_SYNCDATE_FAILD","时间格式错误");
			} else {
				query.eq("recon_date", reconTime);
			}
		} else {
			query.eq("recon_date", LocalDate.now());
		}

		List<ReProcessLog> reProcessLogList = reProcessLogService.list(query);
		for(ReProcessLog Log:reProcessLogList){
			LocalDateTime startTime = LocalDateTime.now();
			DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMdd");
			if("30".equals(Log.getProcessNode()) && "02".equals(Log.getProcessStatus())){

				Log.setProcessNode("40");
				Log.setProcessStatus("01");
				reProcessLogService.updateById(Log);
				QueryWrapper processDtlLog = new QueryWrapper();
				processDtlLog.eq("process_id",Log.getProcessId());
				processDtlLog.eq("node_type","40");
				ReProcessDtlLog reProcessDtlLog = reProcessDtlLogService.getOne(processDtlLog);
				if(reProcessDtlLog != null){
					reProcessDtlLog.setStatus("01");
					reProcessDtlLog.setStartTime(LocalDateTime.now());
					reProcessDtlLogService.updateById(reProcessDtlLog);
				} else {
					ReProcessDtlLog dtlLog = new ReProcessDtlLog();
					dtlLog.setProcessId(Log.getProcessId());
					dtlLog.setNodeId(sequence.nextNo());
					dtlLog.setNodeType("40");
					dtlLog.setBillDate(Log.getBillDate());
					dtlLog.setReconDate(LocalDate.now());
					dtlLog.setStartTime(startTime);
					dtlLog.setStatus("01");
					dtlLog.setProgress("42");
					reProcessDtlLogService.save(dtlLog);//资方账务统计
				}
				//删除账务统计数据
				removeAccountStatiscics(Log.getBillDate());
				//进行账务统计
				accountFundMchPlat(Log.getBillDate().format(fmt),Log.getProcessId(),Log);
			} else if("40".equals(Log.getProcessNode()) && "03".equals(Log.getProcessStatus())){
				log.info("重新进行账务统计");
				//重新进行对账单生成
				QueryWrapper dtlLogQuery = new QueryWrapper();
				dtlLogQuery.eq("process_id", Log.getProcessId());
				dtlLogQuery.eq("node_type", "40");
				ReProcessDtlLog processDtlLog = reProcessDtlLogService.getOne(dtlLogQuery);
				processDtlLog.setStatus("01");
				reProcessDtlLogService.updateById(processDtlLog);
				Log.setProcessStatus("01");
				reProcessLogService.updateById(Log);
				//删除账务统计数据
				removeAccountStatiscics(Log.getBillDate());
				//重新进行账务统计
				accountFundMchPlat(Log.getBillDate().format(fmt),Log.getProcessId(),Log);
			}

		}

	}

	private void removeAccountStatiscics(LocalDate billDay){
		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMdd");
		Map map = new HashMap<>();
		map.put("bill_date",billDay.format(fmt));
		reStatisticsPlat.removeByMap(map);
		reStatisticsFund.removeByMap(map);
		reStatisticsMch.removeByMap(map);
	}

	private void accountFundMchPlat(String billDate,String processId,ReProcessLog reProcessLog){
		String fundMsg = "";
		String mchMsg = "";
		String platMsg = "";
		String errorMsg = "";
		try {
			//资方
			R fund = reStatisticsFund.statisticalFund(billDate);
			if (fund.getMsg() != null) {
				fundMsg = fund.getMsg();
			}

			//商户
			R mch = reStatisticsMch.statisticalMch(billDate);
			if (mch.getMsg() != null) {
				mchMsg = mch.getMsg();
			}

			//平台
			R plat = reStatisticsPlat.statisticalPlat(billDate);
			if (plat.getMsg() != null) {
				platMsg = plat.getMsg();
			}
			errorMsg = fundMsg + mchMsg + platMsg;
			//流程进度
			if (fund.getCode() == 0 && mch.getCode() == 0 && plat.getCode() == 0) {
				updateProcessDtlLog(processId, "02", "40", "");
				updateReProcessLog(processId, "02");
			} else {
				updateProcessDtlLog(processId, "03", "40", errorMsg);
				updateReProcessLog(processId, "03");
				//发送异常至消息中心
				MessageNotifyDto messageNotifyDto = new MessageNotifyDto();
				messageNotifyDto.setEventId("EventId_00012");
				messageNotifyDto.setEventType("2");
				messageNotifyDto.setBillDate(reProcessLog.getBillDate().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
				messageNotifyDto.setReconDate(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
				messageNotifyDto.setReconNode(ReconProcessNodeEnum.ACCT_STATI.getMsg());
				sendMessageNotify.sendExceToMessage(messageNotifyDto);
			}
		} catch (Exception e){
			log.error("账务统计异常失败！！！", e);
			updateProcessDtlLog(reProcessLog.getProcessId(),"03","40",errorMsg);
			updateReProcessLog(reProcessLog.getProcessId(),"03");
			//登记异常差错记录表
			sendMessageNotify.saveExceLog(reProcessLog,"RE_STATISTICS_FAILD",errorMsg);
			//发送异常至消息中心
			MessageNotifyDto messageNotifyDto = new MessageNotifyDto();
			messageNotifyDto.setEventId("EventId_00012");
			messageNotifyDto.setEventType("2");
			messageNotifyDto.setBillDate(reProcessLog.getBillDate().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
			messageNotifyDto.setReconDate(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
			messageNotifyDto.setReconNode(ReconProcessNodeEnum.ACCT_STATI.getMsg());
			log.info("异常捕获通知内容："+messageNotifyDto);
			sendMessageNotify.sendExceToMessage(messageNotifyDto);
		}

	}

	/**
	 * 更新账节点明细
	 * @param processId
	 * @param status
	 */
	private void updateProcessDtlLog(String processId,String status,String progress,String errorMsg){
		//更新明细表
		ReProcessDtlLog updateDtlLog = new ReProcessDtlLog();
		updateDtlLog.setStatus(status);
		updateDtlLog.setProgress(progress);
		updateDtlLog.setEndTime(LocalDateTime.now());
		if(!"".equals(errorMsg)){
			updateDtlLog.setErrorMsg(errorMsg);
		} else {
			updateDtlLog.setErrorMsg(" ");
		}
		UpdateWrapper updateWrapper = new UpdateWrapper();
		updateWrapper.eq("process_id",processId);
		updateWrapper.eq("node_type","40");
		reProcessDtlLogService.update(updateDtlLog,updateWrapper);
	}

	/**
	 * 更新流程状态
	 * @param processId
	 * @param status
	 */
	private void updateReProcessLog(String processId,String status){
		//更新流程表
		ReProcessLog updateLog = new ReProcessLog();
		updateLog.setProcessId(processId);
		updateLog.setProcessStatus(status);
		reProcessLogService.updateById(updateLog);
	}

	private String reg(){
		return "(([0-9]{3}[1-9]|[0-9]{2}[1-9][0-9]{1}|[0-9]{1}[1-9][0-9]{2}|[1-9][0-9]{3})-(((0[13578]|1[02])-(0[1-9]|[12][0-9]|3[01]))|\n" +
				"((0[469]|11)-(0[1-9]|[12][0-9]|30))|(02-(0[1-9]|[1][0-9]|2[0-8]))))|((([0-9]{2})(0[48]|[2468][048]|[13579][26])|\n" +
				"((0[48]|[2468][048]|[3579][26])00))-02-29)$";
	}
}
