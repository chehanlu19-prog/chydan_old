package com.sunyard.woopay.service.recon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.*;
import com.sunyard.woopay.service.recon.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;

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

	@Override
	public void accountStatistics() {
		//查询当日对账流程
		QueryWrapper query = new QueryWrapper();
		query.eq("recon_date", LocalDate.now());
		ReProcessLog Log = reProcessLogService.getOne(query);
		if(Log != null){
			if("30".equals(Log.getProcessNode()) && "20".equals(Log.getProcessStatus())){
				LocalDate reconDay = LocalDate.now();
				LocalDateTime startTime = LocalDateTime.now();
				LocalDate billDay = LocalDate.now().minus(Period.ofDays(1));

				Log.setProcessNode("40");
				Log.setProcessStatus("10");
				reProcessLogService.updateById(Log);

				ReProcessDtlLog dtlLog = new ReProcessDtlLog();
				dtlLog.setProcessId(Log.getProcessId());
				dtlLog.setNodeId(sequence.nextNo());
				dtlLog.setNodeType("10");
				dtlLog.setBillDate(billDay);
				dtlLog.setReconDate(reconDay);
				dtlLog.setStartTime(startTime);
				dtlLog.setStatus("01");
				dtlLog.setProgress("40");
				reProcessDtlLogService.save(dtlLog);//平台账务统计
				dtlLog.setNodeId(sequence.nextNo());
				dtlLog.setProgress("41");
				reProcessDtlLogService.save(dtlLog);//商户账务统计
				dtlLog.setNodeId(sequence.nextNo());
				dtlLog.setProgress("42");
				reProcessDtlLogService.save(dtlLog);//资方账务统计
				DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMdd");
				accountFundMchPlat(billDay.format(fmt),Log.getProcessId());
			} else {
				//邮件通知
			}
		} else {
			//邮件通知
		}
	}

	private void accountFundMchPlat(String billDate,String processId){
		R fund = reStatisticsFund.statisticalFund(billDate);
		R mch = reStatisticsMch.statisticalMch(billDate);
		R plat = reStatisticsPlat.statisticalPlat(billDate);
		String fundMsg = "";
		String mchMsg = "";
		String platMsg = "";
		if(fund.getMsg()!=null){
			fundMsg = fund.getMsg();
		}
		if(mch.getMsg()!=null){
			mchMsg = mch.getMsg();
		}
		if(plat.getMsg()!=null){
			platMsg = plat.getMsg();
		}
		//资方
		if(fund.getCode() == 0){
			updateProcessDtlLog(processId,"02","42",fundMsg);
		} else {
			updateProcessDtlLog(processId,"03","42",fundMsg);
		}
		//商户
		if(mch.getCode() == 0){
			updateProcessDtlLog(processId,"02","41",mchMsg);
		} else {
			updateProcessDtlLog(processId,"03","41",mchMsg);
		}
		//平台
		if(plat.getCode() == 0){
			updateProcessDtlLog(processId,"02","40",platMsg);
		} else {
			updateProcessDtlLog(processId,"03","40",platMsg);
		}
		//流程进度
		if("".equals(fundMsg) && "".equals(mchMsg) && "".equals(platMsg)){
			updateReProcessLog(processId,"02");
		} else {
			updateReProcessLog(processId,"03");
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
		if(!"".equals(errorMsg)){
			updateDtlLog.setErrorMsg(errorMsg);
		} else {
			updateDtlLog.setErrorMsg(" ");
		}
		UpdateWrapper updateWrapper = new UpdateWrapper();
		updateWrapper.eq("process_id",processId);
		if(progress != null){
			updateWrapper.eq("progress",progress);
		}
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
}
