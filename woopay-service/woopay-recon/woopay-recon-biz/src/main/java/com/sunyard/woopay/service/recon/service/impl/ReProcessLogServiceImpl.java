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
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.ReProcessDtlLog;
import com.sunyard.woopay.common.core.constant.enums.ReconProcessStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.ReconProgressEnum;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.entity.ReProcessDtlLog;
import com.sunyard.woopay.data.entity.ReProcessLog;
import com.sunyard.woopay.data.mapper.ReProcessLogMapper;
import com.sunyard.woopay.service.recon.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.text.DateFormat;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.*;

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

	private String errorMsg="";

	@Override
	public void processLogStart(String startTime,String endTime) {
		//获取时间段
		List<Date> dateList = new ArrayList<>();
		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMdd");
		String billDate = fmt.format(LocalDateTime.now().minus(Period.ofDays(1)));
		if(startTime != null && endTime != null){
			dateList = getDateList(startTime,endTime);
		}

		//查询当日对账进度表
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("recon_date",LocalDateTime.now());
		ReProcessLog processLog = super.getOne(queryWrapper);
		//存在对账记录
		if(processLog != null){
			//查询同步节点
			if("10".equals(processLog.getProcessNode())){
				//检查节点执行状态
				billDate = processLog.getBillDate().toLocalDate().format(fmt);
				checkStatus(processLog.getProcessStatus(),processLog.getProcessId(),billDate);
			}
		} else {
			//新建对账进度及对账节点明细
			String processId = startNewReProcessLog();
			//执行数据同步
			R msg = reOrderPlatDataService.insertReOrderPlatDataForOrder(processId,billDate);
			R msg1 = reOrderPlatDataService.insertReOrderPlatDataForReFund(processId,billDate);
			R msg2 = reGalleryPlatDataService.insertReGalleryPlatDataForGallery(processId,billDate);
			R msg3 = reGalleryPlatDataService.insertReGalleryPlatDataForSplit(processId,billDate);
			if(msg.getMsg()!=null){
				errorMsg = errorMsg +","+msg.getMsg();
			}
			if(msg1.getMsg()!=null){
				errorMsg = errorMsg +","+msg1.getMsg();
			}
			if(msg2.getMsg()!=null){
				errorMsg = errorMsg +","+msg2.getMsg();
			}
			if(msg3.getMsg()!=null){
				errorMsg = errorMsg +","+msg3.getMsg();
			}
			errorMsg = errorMsg.substring(1,errorMsg.length());
			if(msg.getCode()==0 && msg1.getCode()==0 &&msg2.getCode()==0 &&msg3.getCode()==0){
				updateReProcessLog(processId,"02",errorMsg.trim());
				errorMsg="";
			} else {
				updateReProcessLog(processId,"03",errorMsg.trim());
				errorMsg="";
				//通知
				/*MessageNotifyRequestDto sendNotifyReqDto = new MessageNotifyRequestDto();
				Map<String,Object> templateParam = new HashMap<>();
				templateParam.put("errorMsg",msg.getMsg()+msg1.getMsg()+msg2.getMsg()+msg3.getMsg());
				EventParam eventParam = new EventParam();
				eventParam.setAddress(appletUrl);
				sendNotifyReqDto.setEventId("EventId_00004");
				sendNotifyReqDto.setEventParam(eventParam);
				messageNotifyFeign.sendNotify(sendNotifyReqDto, SecurityConstants.FROM_IN);*/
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
		LocalDateTime reconDay = LocalDateTime.now();
		LocalDateTime billDay = LocalDateTime.now().minus(Period.ofDays(1));
		//新增对账进度
		ReProcessLog processLog = new ReProcessLog();
		processLog.setProcessId(processId);
		processLog.setBillDate(billDay);
		processLog.setReconDate(reconDay);
		processLog.setStartTime(reconDay);
		processLog.setProcessNode("10");
		processLog.setProcessStatus("01");
		super.save(processLog);
		//新增对账节点明细
		ReProcessDtlLog reProcessDtlLog = new ReProcessDtlLog();
		reProcessDtlLog.setNodeId(sequence.nextNo());
		reProcessDtlLog.setProcessId(processId);
		reProcessDtlLog.setNodeType("10");
		reProcessDtlLog.setBillDate(billDay);
		reProcessDtlLog.setReconDate(reconDay);
		reProcessDtlLog.setStartTime(reconDay);
		reProcessDtlLog.setStatus("01");
		reProcessDtlLogService.save(reProcessDtlLog);
		return processId;
	}

	/**
	 * 更新对账进度及对账节点明细
	 * @param processId
	 * @param status
	 */
	private void updateReProcessLog(String processId,String status,String errorMsg){
		ReProcessLog updateLog = new ReProcessLog();
		updateLog.setProcessId(processId);
		updateLog.setProcessStatus(status);
		super.updateById(updateLog);
		ReProcessDtlLog updateDtlLog = new ReProcessDtlLog();
		updateDtlLog.setStatus(status);
		if(!"".equals(errorMsg)){
			updateDtlLog.setErrorMsg(errorMsg);
		}
		UpdateWrapper updateWrapper = new UpdateWrapper();
		updateWrapper.eq("process_id",processId);
		reProcessDtlLogService.update(updateDtlLog,updateWrapper);
	}

	/**
	 * 检查节点状态
	 * @param status
	 * @param processId
	 */
	private void checkStatus(String status,String processId,String billDate){

		if("01".equals(status)){
			log.debug("正在进行对账，请勿重复操作");
		} else if("03".equals(status)){
			LocalDateTime reconDay = LocalDateTime.now();
			ReProcessLog process = new ReProcessLog();
			process.setProcessId(processId);
			process.setReconDate(reconDay);
			process.setStartTime(reconDay);
			process.setProcessNode("10");
			process.setProcessStatus("01");
			super.updateById(process);
			//查询对账明细节点
			QueryWrapper queryWrapper = new QueryWrapper();
			queryWrapper.eq("process_id",processId);
			queryWrapper.eq("node_type","10");
			ReProcessDtlLog dtlLog = reProcessDtlLogService.getOne(queryWrapper);
			//更新节点状态
			dtlLog.setStatus("01");
			reProcessDtlLogService.updateById(dtlLog);
			//清除同步数据
			reOrderPlatDataService.removeReOrderPlatData(billDate);
			reGalleryPlatDataService.removeReGalleryPlatData(billDate);
			//重新执行同步数据
			R msg = reOrderPlatDataService.insertReOrderPlatDataForOrder(processId,billDate);
			R msg1 = reOrderPlatDataService.insertReOrderPlatDataForReFund(processId,billDate);
			R msg2 = reGalleryPlatDataService.insertReGalleryPlatDataForGallery(processId,billDate);
			R msg3 = reGalleryPlatDataService.insertReGalleryPlatDataForSplit(processId,billDate);
			if(msg.getMsg()!=null){
				errorMsg = errorMsg +","+msg.getMsg();
			}
			if(msg1.getMsg()!=null){
				errorMsg = errorMsg +","+msg1.getMsg();
			}
			if(msg2.getMsg()!=null){
				errorMsg = errorMsg +","+msg2.getMsg();
			}
			if(msg3.getMsg()!=null){
				errorMsg = errorMsg +","+msg3.getMsg();
			}
			errorMsg = errorMsg.substring(1,errorMsg.length());
			if(msg.getCode()==0 && msg1.getCode()==0 &&msg2.getCode()==0 &&msg3.getCode()==0){
				updateReProcessLog(processId,"02",errorMsg.trim());
				errorMsg="";
			} else {
				updateReProcessLog(processId,"03",errorMsg.trim());
				errorMsg="";
				//通知
				/*MessageNotifyRequestDto sendNotifyReqDto = new MessageNotifyRequestDto();
				Map<String,Object> templateParam = new HashMap<>();
				templateParam.put("errorMsg",msg.getMsg()+msg1.getMsg()+msg2.getMsg()+msg3.getMsg());
				EventParam eventParam = new EventParam();
				eventParam.setAddress(appletUrl);
				sendNotifyReqDto.setEventId("EventId_00004");
				sendNotifyReqDto.setEventParam(eventParam);
				messageNotifyFeign.sendNotify(sendNotifyReqDto, SecurityConstants.FROM_IN);*/
			}
		}

	}

	public static void main(String[] args) {
		System.out.println(new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date()));
		System.out.println(LocalDateTime.now());
		String startTime = "20220103";
		String endTime = "20220105";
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
		System.out.println(days);

		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMdd");
		String billDate = fmt.format(LocalDateTime.now().minus(Period.ofDays(1)));
		System.out.println(billDate);
	}
}
