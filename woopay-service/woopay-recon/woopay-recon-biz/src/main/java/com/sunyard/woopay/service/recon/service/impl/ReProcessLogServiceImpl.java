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
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.ReProcessDtlLog;
import com.sunyard.woopay.data.entity.ReProcessLog;
import com.sunyard.woopay.data.mapper.OrderLogGalleryMapper;
import com.sunyard.woopay.data.mapper.OrderLogSplitMapper;
import com.sunyard.woopay.data.mapper.ReProcessLogMapper;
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

	/*@Autowired(required = false)
	private MessageNotifyFeign messageNotifyFeign;*/

	@Autowired
	private ReProcessDtlLogService reProcessDtlLogService;

	@Autowired
	private ReOrderPlatDataService reOrderPlatDataService;

	@Autowired
	private ReGalleryPlatDataService reGalleryPlatDataService;

	@Autowired
	private OrderLogSplitMapper orderLogSplitMapper;

	@Autowired
	private OrderLogGalleryMapper orderLogGalleryMapper;

	@Override
	public void processLogStart(String startTime,String endTime) throws InterruptedException{
		//获取时间段
		List<Date> dateList = new ArrayList<>();
		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMdd");
		String billDate = fmt.format(LocalDateTime.now().minus(Period.ofDays(1)));
		if(startTime != null && endTime != null){
			dateList = getDateList(startTime,endTime);
		}
		//更新通道表及分账表交易日期
		orderLogGalleryMapper.updateGalleryTrxPayTimeOne();
		orderLogGalleryMapper.updateGalleryTrxPayTimeTwo();
		orderLogSplitMapper.updateSplitTrxPayTime();
		//查询当日对账进度表
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("recon_date",LocalDate.now());
		ReProcessLog processLog = super.getOne(queryWrapper);
		//存在对账记录
		if(processLog != null){
			//查询同步节点
			if("10".equals(processLog.getProcessNode())){
				//检查节点执行状态
				billDate = processLog.getBillDate().format(fmt);
				checkStatus(processLog.getProcessId(),billDate);
			}

		} else {
			String orderMsg = "";
			String galleryMsg = "";
			//新建对账进度及对账节点明细
			String processId = startNewReProcessLog();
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
				//通知
				errorMessage(galleryMsg);
			}

			//支付数据同步
			QueryWrapper query = new QueryWrapper();
			query.eq("process_id",processId);
			query.eq("progress","11");
			ReProcessDtlLog dtlLog = reProcessDtlLogService.getOne(query);
			if("02".equals(dtlLog.getStatus())){
				R order = reOrderPlatDataService.insertReOrderPlatDate(processId,billDate);
				if(order.getMsg()!=null){
					orderMsg = order.getMsg();
				}
				//订单节点明细更新
				if(order.getCode()==0){
					updateReProcessDtlLog(processId,"02","10",orderMsg);
				} else {
					updateReProcessDtlLog(processId,"03","10",orderMsg);
					//通知
					errorMessage(orderMsg);
				}
			}


			//流程状态更新
			QueryWrapper queryDtl = new QueryWrapper();
			queryDtl.eq("process_id",processId);
			queryDtl.eq("progress","10");
			ReProcessDtlLog dtlLog1 = reProcessDtlLogService.getOne(queryDtl);
			if("02".equals(dtlLog1.getStatus())){
				updateReProcessLog(processId,"02");
			} else {
				updateReProcessLog(processId,"03");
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

	/**
	 * 新建对账进度及对账节点明细
	 */
	private String startNewReProcessLog() {
		String processId = sequence.nextNo();
		LocalDate reconDay = LocalDate.now();
		LocalDateTime startTime = LocalDateTime.now();
		LocalDate billDay = LocalDate.now().minus(Period.ofDays(1));
		//新增对账进度
		ReProcessLog processLog = new ReProcessLog();
		processLog.setProcessId(processId);
		processLog.setBillDate(billDay);
		processLog.setReconDate(reconDay);
		processLog.setStartTime(startTime);
		processLog.setProcessNode("10");
		processLog.setProcessStatus("01");
		super.save(processLog);
		//新增对账节点明细
		ReProcessDtlLog reProcessSync = new ReProcessDtlLog();
		reProcessSync.setNodeId(sequence.nextNo());
		reProcessSync.setProcessId(processId);
		reProcessSync.setNodeType("10");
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
	private void updateReProcessDtlLog(String processId,String status,String progress,String errorMsg){
		//更新明细表
		ReProcessDtlLog updateDtlLog = new ReProcessDtlLog();
		updateDtlLog.setStatus(status);
		updateDtlLog.setProgress(progress);
		if(!"".equals(errorMsg)){
			updateDtlLog.setErrorMsg(errorMsg);
		} else {
			updateDtlLog.setErrorMsg(" ");
		}
		UpdateWrapper updateWrapper = new UpdateWrapper();
		updateWrapper.eq("process_id",processId);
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
	private void checkStatus(String processId,String billDate) throws InterruptedException{
		//检查平台通道数据
		ReGalleryPlatDate(processId,billDate);
		//检查平台订单数据
		ReOrderPlatDate(processId,billDate);
	}


	private void ReOrderPlatDate(String processId,String billDate){
		//检查节点明细
		QueryWrapper dtl = new QueryWrapper();
		dtl.eq("process_id",processId);
		dtl.eq("node_type","10");
		ReProcessDtlLog orderLog = reProcessDtlLogService.getOne(dtl);
		if("01".equals(orderLog.getStatus()) && "10".equals(orderLog.getProgress())){
			log.info("正在进行支付数据同步，请勿重复操作");
		} else if("03".equals(orderLog.getStatus()) && "10".equals(orderLog.getProgress())){
			log.info("平台订单数据错误，正在重新同步");
			//修改进度表状态
			ReProcessLog process = new ReProcessLog();
			process.setProcessId(processId);
			process.setReconDate(LocalDate.now());
			process.setStartTime(LocalDateTime.now());
			process.setProcessNode("10");
			process.setProcessStatus("01");
			super.updateById(process);
			//更新对账明细节点
			UpdateWrapper updateWrapper = new UpdateWrapper();
			updateWrapper.eq("process_id",processId);
			ReProcessDtlLog updateLog = new ReProcessDtlLog();
			updateLog.setStatus("01");
			updateLog.setProgress("10");
			reProcessDtlLogService.update(updateLog,updateWrapper);
			//清除平台订单数据
			reOrderPlatDataService.removeReOrderPlatData(billDate);
			//重新执行平台订单数据同步
			R order = reOrderPlatDataService.insertReOrderPlatDate(processId,billDate);
			String orderMsg = "";
			if(order.getMsg()!=null){
				orderMsg = order.getMsg();
			}
			if(order.getCode()==0 ){
				updateReProcessDtlLog(processId,"02","10",orderMsg);
				updateReProcessLog(processId,"02");
			} else {
				updateReProcessDtlLog(processId,"03","10",orderMsg);
				updateReProcessLog(processId,"03");
				//通知
				errorMessage(orderMsg);
			}
		}
	}


	private void ReGalleryPlatDate(String processId,String billDate) throws InterruptedException{
		//检查节点明细
		QueryWrapper dtl = new QueryWrapper();
		dtl.eq("process_id",processId);
		dtl.eq("node_type","10");
		ReProcessDtlLog orderLog = reProcessDtlLogService.getOne(dtl);
		if("01".equals(orderLog.getStatus()) && "11".equals(orderLog.getProgress())){
			log.info("正在进行通道数据同步，请勿重复操作");
		} else if("03".equals(orderLog.getStatus()) && "11".equals(orderLog.getProgress())){
			log.info("通道订单数据错误，正在重新同步");
			//修改进度表状态
			ReProcessLog process = new ReProcessLog();
			process.setProcessId(processId);
			process.setReconDate(LocalDate.now());
			process.setStartTime(LocalDateTime.now());
			process.setProcessNode("10");
			process.setProcessStatus("01");
			super.updateById(process);
			//更新对账明细节点
			UpdateWrapper updateWrapper = new UpdateWrapper();
			updateWrapper.eq("process_id",processId);
			ReProcessDtlLog updateLog = new ReProcessDtlLog();
			updateLog.setStatus("01");
			updateLog.setProgress("11");
			reProcessDtlLogService.update(updateLog,updateWrapper);
			//清除通道订单数据
			reGalleryPlatDataService.removeReGalleryPlatData(billDate);
			//重新执行通道订单数据同步
			R gallery = reGalleryPlatDataService.insertReGalleryPlatData(processId, billDate);
			String galleryMsg = "";
			if(gallery.getMsg()!=null){
				galleryMsg = gallery.getMsg();
			}
			if(gallery.getCode()==0 ){
				updateReProcessDtlLog(processId,"02","11",galleryMsg);
				updateReProcessLog(processId,"02");
			} else {
				updateReProcessDtlLog(processId,"03","11",galleryMsg);
				updateReProcessLog(processId,"03");
				//通知
				errorMessage(galleryMsg);
			}
		}
	}

	private void errorMessage(String errorMsg){
		/*MessageNotifyRequestDto sendNotifyReqDto = new MessageNotifyRequestDto();
		Map<String,Object> templateParam = new HashMap<>();
		templateParam.put("errorMsg",errorMsg);
		EventParam eventParam = new EventParam();
		eventParam.setAddress(appletUrl);
		sendNotifyReqDto.setEventId("EventId_00004");
		sendNotifyReqDto.setEventParam(eventParam);
		messageNotifyFeign.sendNotify(sendNotifyReqDto, SecurityConstants.FROM_IN);*/
	}

	@Override
	public List<ReProcessLog> queryOrderReconData(String reconDate) {
		return baseMapper.queryOrderReconData(reconDate);
	}
}
