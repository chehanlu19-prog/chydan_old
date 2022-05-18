/*
 *    Copyright (c) 2018-2025, woopay All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice,
 * this list of conditions and the following disclaimer.
 * Redistributions in binary form must reproduce the above copyright
 * notice, this list of conditions and the following disclaimer in the
 * documentation and/or other materials provided with the distribution.
 * Neither the name of the pig4cloud.com developer nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 * Author: woopay
 */
package com.sunyard.woopay.service.recon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.constant.enums.ReconProcessNodeEnum;
import com.sunyard.woopay.common.core.constant.enums.ReconProcessStatusEnum;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.*;
import com.sunyard.woopay.data.mapper.OrderLogPayMapper;
import com.sunyard.woopay.data.mapper.OrderLogRefundMapper;
import com.sunyard.woopay.data.mapper.ReProcessLogMapper;
import com.sunyard.woopay.service.recon.dto.MessageNotifyDto;
import com.sunyard.woopay.service.recon.manager.SendMessageNotify;
import com.sunyard.woopay.service.recon.service.ReGalleryPlatDataService;
import com.sunyard.woopay.service.recon.service.ReOrderPlatDataService;
import com.sunyard.woopay.service.recon.service.ReProcessDtlLogService;
import com.sunyard.woopay.service.recon.service.ReProcessLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.klock.annotation.Klock;
import org.springframework.stereotype.Service;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 对账进度表
 *
 * @author li.xiang
 * @date 2022-03-03 16:44:37
 */
@Slf4j
@Service
public class ReProcessLogServiceImpl extends ServiceImpl<ReProcessLogMapper, ReProcessLog> implements ReProcessLogService {

	@Override
	public List<ReProcessLog> queryGalleryReconData(String reconDate) {
		return baseMapper.queryGalleryReconData(reconDate);
	}

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private ReProcessDtlLogService reProcessDtlLogService;

	@Autowired
	private ReOrderPlatDataService reOrderPlatDataService;

	@Autowired
	private ReGalleryPlatDataService reGalleryPlatDataService;

	@Autowired
	private OrderLogPayMapper orderLogPayMapper;

	@Autowired
	private OrderLogRefundMapper orderLogRefundMapper;

	@Autowired
	private SendMessageNotify sendMessageNotify;

	@Autowired
	private ReProcessLogService reProcessLogService;

	@Override
	public void processLogStart(String billDateI) throws Exception{
		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
		if(StringUtils.isNotEmpty(billDateI)){
			try {
				// 如果throw java.text.ParseException或者NullPointerException，就说明格式不对
				SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
				// 设置lenient为false. 否则SimpleDateFormat会比较宽松地验证日期，比如2007/02/29会被接受，并转换成2007/03/01
				format.setLenient(false);
				format.parse(billDateI);
			}catch (Exception e){
				throw new BusinessProcessFailException("RE_SYNCDATE_FAILD","时间格式错误");
			}
		} else {
			billDateI = fmt.format(LocalDate.now().minus(Period.ofDays(1)));
		}

		//查询当日对账进度表
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("bill_date",billDateI);
		ReProcessLog processLog = super.getOne(queryWrapper);
		LocalDate LbillDate = LocalDate.parse(billDateI,fmt);
		DateTimeFormatter fmt1 = DateTimeFormatter.ofPattern("yyyyMMdd");
		String billDate = fmt1.format(LbillDate);

		//同步下一日对比标识内容状态
//		syncNextDayStatus(billDate);

		String errorMsg = "";
		//存在对账记录
		if(processLog != null){
			//查询同步节点
			if("10".equals(processLog.getProcessNode())){
				//检查节点执行状态
				billDate = processLog.getBillDate().format(fmt1);
				checkStatus(processLog.getProcessId(),billDate,processLog);
			} else {
				log.info("=========》数据同步存在当前日期进度。");
			}

		} else {
			String orderMsg = "";
			String galleryMsg = "";
			ReProcessLog reProcessLog = new ReProcessLog();
			try {
				//新建对账进度及对账节点明细
				String processId = startNewReProcessLog(billDate);
				reProcessLog.setProcessId(processId);
				reProcessLog.setBillDate(LbillDate);
				//通道数据同步
				R gallery = reGalleryPlatDataService.insertReGalleryPlatData(processId,billDate);
				if(gallery.getMsg()!=null){
					galleryMsg = gallery.getMsg();
				}
				//通道节点明细更新
				if(gallery.getCode()==0){
					updateReProcessDtlLog(processId,"02","11",galleryMsg);
				} else {
					updateReProcessDtlLog(processId,"03","11",galleryMsg);
				}
				//支付数据同步
				QueryWrapper query = new QueryWrapper();
				query.eq("process_id", processId);
				query.eq("progress", "11");
				ReProcessDtlLog dtlLog = reProcessDtlLogService.getOne(query);
				R order = new R();
				if ("02".equals(dtlLog.getStatus())) {
					order = reOrderPlatDataService.insertReOrderPlatDate(processId, billDate);
					if (order.getMsg() != null) {
						orderMsg = order.getMsg();
					}
					//订单节点明细更新
					if (order.getCode() == 0) {
						updateReProcessDtlLog(processId, "02", "10", orderMsg);
					} else {
						updateReProcessDtlLog(processId, "03", "10", orderMsg);
					}
				}
				errorMsg = gallery.getMsg() + order.getMsg();

				//流程状态更新
				QueryWrapper queryDtl = new QueryWrapper();
				queryDtl.eq("process_id", processId);
				queryDtl.eq("progress", "10");
				ReProcessDtlLog dtlLog1 = reProcessDtlLogService.getOne(queryDtl);
				if ("02".equals(dtlLog1.getStatus())) {
					updateReProcessLog(processId, "02");
				} else {
					updateReProcessLog(processId, "03");
					// 发送通知
					sendMessageNotify(reProcessLog);
				}
			} catch (Exception e){
				log.error("数据同步异常！！！", e);
				String errorCode = null;
				if (e instanceof BusinessProcessFailException) {
					errorCode =((BusinessProcessFailException) e).getErrCode();
					errorMsg = ((BusinessProcessFailException) e).getMessage();
				}else{
					errorCode ="RE_ORDER_FAILD";
					errorMsg = e.getMessage();
				}
				//更新对账总进度 执行状态：失败
				reProcessLogService.updateExecStatus(reProcessLog,ReconProcessStatusEnum.EXEC_FAILD.getCode());
				//登记异常差错记录表
				sendMessageNotify.saveExceLog(reProcessLog,errorCode,errorMsg);
				// 发送通知
				sendMessageNotify(reProcessLog);
			}
		}

	}

	@Override
	public void processLogBatchStart(List<Date> billDate) {
		List<Date> list = new ArrayList();
		//检查传入的批量时间是否已对账
		if(billDate != null && billDate.size()>0){
			for(int i=0;i<billDate.size();i++){
				QueryWrapper queryWrapper = new QueryWrapper();
				queryWrapper.eq("bill_date",billDate.get(i));
				ReProcessLog processLogList = super.getOne(queryWrapper);
				//未查询到对账记录
				if(processLogList == null){
					list.add(billDate.get(i));
					//对未查询到记录的记账日期，进行数据同步，调用多线程

				}
			}
		}
	}

	@Override
	public boolean updateExecStatus(ReProcessLog reProcessLog, String status) {
		ReProcessLog upData = new ReProcessLog();
		upData.setProcessId(reProcessLog.getProcessId());
		upData.setProcessStatus(status);
		if(reProcessLog.getProcessNode() != null){
			upData.setProcessNode(reProcessLog.getProcessNode());
		}
		if(reProcessLog.getReconDate() != null){
			upData.setReconDate(reProcessLog.getReconDate());
		}
		return super.updateById(upData);
	}

	/**
	 * 获取前后时间之间的全部时间List
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	private List<Date> getDateList(String startTime,String endTime){
		List<Date> days = new ArrayList<>();
		DateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
		try{
			Date start = dateFormat.parse(startTime);
			Date end = dateFormat.parse(endTime);

			Calendar tempStart = Calendar.getInstance();
			tempStart.setTime(start);

			Calendar tempEnd = Calendar.getInstance();
			tempEnd.setTime(end);

			tempEnd.add(Calendar.DATE,+1);
			while (tempStart.before(tempEnd)){
				days.add(tempStart.getTime());
				tempStart.add(Calendar.DAY_OF_YEAR,1);
			}
		} catch (Exception e){
			e.printStackTrace();
		}
		return null;
	}

//	/**
//	 * 同步下一日对比标识内容状态
//	 */
//	public void syncNextDayStatus(String billDate){
//		QueryWrapper syncQuery = new QueryWrapper();
//		syncQuery.eq("next_recon_flag","1");
//		List<ReOrderPlatData> list = reOrderPlatDataService.list(syncQuery);
//		for(ReOrderPlatData orderPlatData:list){
//			if(StringUtils.equals(orderPlatData.getOrderType(),"02")){
//				// 同步退款订单数据
//				OrderLogRefund orderLogRefund = orderLogRefundMapper.getSyncStatus(orderPlatData.getOrderId());
//				if(StringUtils.isNotEmpty(orderLogRefund.getRefundTime()) && StringUtils.equals(orderLogRefund.getRefundTime().substring(0,8), billDate)){
//					// 退款完成时间不为空，并且跟账单日期（退款创建时间）是同一天，说明"退款成功"
//					orderPlatData.setTxnStatus(orderLogRefund.getRefundStatus());
//				}
//				orderPlatData.setSplitStatus(orderLogRefund.getSplitStatus());
//			} else {
//				// 同步支付、还款订单数据
//				OrderLogPay orderPay = orderLogPayMapper.getSyncStatus(orderPlatData.getOrderId());
//				orderPlatData.setFunderPayStatus(orderPay.getFunderPayStatus());
//				orderPlatData.setSplitStatus(orderPay.getSplitStatus());
//			}
//			reOrderPlatDataService.updateById(orderPlatData);
//		}
//	}

	/**
	 * 新建对账进度及对账节点明细
	 */
	private String startNewReProcessLog(String billDateO) {
		String processId = sequence.nextNo();
		LocalDate reconDay = LocalDate.now();
		LocalDateTime startTime = LocalDateTime.now();

		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMdd");
		LocalDate billDay = LocalDate.parse(billDateO,fmt);
		//新增对账进度
		ReProcessLog processLog = new ReProcessLog();
		processLog.setProcessId(processId);
		processLog.setBillDate(billDay);
		processLog.setReconDate(reconDay);
		processLog.setStartTime(startTime);
		processLog.setProcessNode(ReconProcessNodeEnum.DATA_SYS.getCode());
		processLog.setProcessStatus("01");
		super.save(processLog);
		//新增对账节点明细
		ReProcessDtlLog reProcessSync = new ReProcessDtlLog();
		reProcessSync.setNodeId(sequence.nextNo());
		reProcessSync.setProcessId(processId);
		reProcessSync.setNodeType(ReconProcessNodeEnum.DATA_SYS.getCode());
		reProcessSync.setBillDate(billDay);
		reProcessSync.setReconDate(reconDay);
		reProcessSync.setStartTime(startTime);
		reProcessSync.setStatus("01");
		reProcessSync.setProgress("11");
		reProcessDtlLogService.save(reProcessSync);//新增通道账单数据同步

		/*reProcessSync.setNodeId(sequence.nextNo());
		reProcessSync.setProgress("10");
		reProcessDtlLogService.save(reProcessSync);*///新增平台订单数据同步
		return processId;
	}

	/**
	 * 更新账节点明细
	 * @param processId
	 * @param status
	 */
	private void updateReProcessDtlLog(String processId,String status,String progress,String errorMsg) throws Exception{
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
		updateWrapper.eq("node_type","10");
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
		super.updateById(updateLog);
	}

	/**
	 * 检查节点状态
	 * @param processId
	 */
	@Klock(keys = {"billDate"})
	private void checkStatus(String processId,String billDate,ReProcessLog processLog) throws Exception{
		QueryWrapper dtl = new QueryWrapper();
		dtl.eq("process_id",processId);
		dtl.eq("node_type","10");
		ReProcessDtlLog orderLog = reProcessDtlLogService.getOne(dtl);
		if("03".equals(orderLog.getStatus())){
			//更新对账进度表及明细表
			reUpdatePlatDate(processId,orderLog);
			//检查平台通道数据
			R gallery = reGalleryPlatDate(processId,billDate);
			if(gallery.getCode()==0){
				updateReProcessDtlLog(processId,"02","11"," ");
			} else {
				updateReProcessDtlLog(processId,"03","11", gallery.getMsg());
				updateReProcessLog(processId,"03");
			}
			//查询通道更新情况
			QueryWrapper reUpdateQ = new QueryWrapper();
			reUpdateQ.eq("process_id",processId);
			reUpdateQ.eq("node_type","10");
			ReProcessDtlLog reUpdateLog = reProcessDtlLogService.getOne(reUpdateQ);
			if("02".equals(reUpdateLog.getStatus())){
				//检查平台订单数据
				R order = reOrderPlatDate(processId,billDate);
				if(order.getCode()==0 && gallery.getCode()==0){
					updateReProcessDtlLog(processId,"02","10"," ");
					updateReProcessLog(processId,"02");
				} else {
					String errorMsg = gallery.getMsg()+order.getMsg();
					updateReProcessDtlLog(processId,"03","10",order.getMsg());
					updateReProcessLog(processId,"03");
					//发送异常至消息中心
					MessageNotifyDto messageNotifyDto = new MessageNotifyDto();
					messageNotifyDto.setEventId("EventId_00012");
					messageNotifyDto.setEventType("2");
					messageNotifyDto.setBillDate(orderLog.getBillDate().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
					messageNotifyDto.setReconDate(processLog.getReconDate().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
					messageNotifyDto.setReconNode(ReconProcessNodeEnum.DATA_SYS.getMsg());
					sendMessageNotify.sendExceToMessage(messageNotifyDto);
				}
			}
		} else {
			log.info("=========》数据同步存在当前日期进度。");
		}

	}

	private void reUpdatePlatDate(String processId,ReProcessDtlLog orderLog) throws Exception{
		//修改进度表状态
		ReProcessLog process = new ReProcessLog();
		process.setProcessId(processId);
		process.setReconDate(LocalDate.now());
		process.setStartTime(LocalDateTime.now());
		process.setProcessNode("10");
		process.setProcessStatus("01");
		super.updateById(process);
		//更新对账明细节点
		orderLog.setStatus("01");
		orderLog.setProgress("11");
		reProcessDtlLogService.updateById(orderLog);
	}


	private R reOrderPlatDate(String processId,String billDate) throws Exception{
		log.info("平台订单数据，正在重新同步");
		//清除平台订单数据
		reOrderPlatDataService.removeReOrderPlatData(billDate);
		//重新执行平台订单数据同步
		R order = reOrderPlatDataService.insertReOrderPlatDate(processId,billDate);
		String orderMsg = "";
		if(order.getMsg()!=null){
			orderMsg = order.getMsg();
			return R.failed(orderMsg);
		} else {
			return R.ok();
		}

	}


	private R reGalleryPlatDate(String processId,String billDate) throws Exception{
		log.info("通道订单数据错误，正在重新同步");
		//清除通道订单数据
		reGalleryPlatDataService.removeReGalleryPlatData(billDate);
		//重新执行通道订单数据同步
		R gallery = reGalleryPlatDataService.insertReGalleryPlatData(processId, billDate);
		String galleryMsg = "";
		if(gallery.getMsg()!=null){
			galleryMsg = gallery.getMsg();
			return R.failed(galleryMsg);
		} else {
			return R.ok();
		}

	}

	@Override
	public List<ReProcessLog> queryOrderReconData(String reconDate, String billDate) {
		return baseMapper.queryOrderReconData(reconDate, billDate);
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
		messageNotifyDto.setReconNode(ReconProcessNodeEnum.DATA_SYS.getMsg());
		sendMessageNotify.sendExceToMessage(messageNotifyDto);
	}

	private String reg(){
		return "(([0-9]{3}[1-9]|[0-9]{2}[1-9][0-9]{1}|[0-9]{1}[1-9][0-9]{2}|[1-9][0-9]{3})-(((0[13578]|1[02])-(0[1-9]|[12][0-9]|3[01]))|\n" +
				"((0[469]|11)-(0[1-9]|[12][0-9]|30))|(02-(0[1-9]|[1][0-9]|2[0-8]))))|((([0-9]{2})(0[48]|[2468][048]|[13579][26])|\n" +
				"((0[48]|[2468][048]|[3579][26])00))-02-29)$";
	}
}
