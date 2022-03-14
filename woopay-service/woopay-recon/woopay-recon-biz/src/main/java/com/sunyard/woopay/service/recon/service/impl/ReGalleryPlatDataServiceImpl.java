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

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.OrderLogGallery;
import com.sunyard.woopay.data.entity.OrderLogGalleryRemark;
import com.sunyard.woopay.data.entity.ReGalleryPlatData;
import com.sunyard.woopay.data.mapper.ReGalleryBillDataMapper;
import com.sunyard.woopay.data.mapper.ReGalleryPlatDataMapper;
import com.sunyard.woopay.service.recon.service.ReGalleryPlatDataService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.klock.annotation.Klock;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 平台通道数据表
 *
 * @author li.xiang
 * @date 2022-03-03 16:44:37
 */
@Slf4j
@Service
public class ReGalleryPlatDataServiceImpl extends ServiceImpl<ReGalleryPlatDataMapper, ReGalleryPlatData> implements ReGalleryPlatDataService {

	private String galleryErrorMsg="";
	@Autowired
	private ReGalleryPlatDataMapper reGalleryPlatDataMapper;

	@Override
	public void removeReGalleryPlatData(String billDate) {
		reGalleryPlatDataMapper.removeReGalleryBillData(billDate);
	}


	private R insertReGalleryPlatDataForSplit(String processId,String billDate) {
		int success = 0;
		int orderNum = reGalleryPlatDataMapper.getSplitMax(billDate);
		if(orderNum == 0){
			return R.ok();
		}
		log.info("orderNum===="+orderNum);
		int num = 0;
		int forSize = 1;
		if(orderNum>1000){
			forSize = orderNum/1000;
		}
		log.info("forSize===="+forSize);
		for(int i=0;i<forSize;i++){
			success = reGalleryPlatDataMapper.insertReGalleryBillDataForSplit(processId,billDate,num,1000);
			num += 1000;
		}
		if(success>0){
			return R.ok();
		}else {
			return R.failed("分账流水同步失败");
		}
	}


	private R insertReGalleryPlatDataForGallery(String processId,String billDate) {
		int success = 0;
		int orderNum = reGalleryPlatDataMapper.getGalleryMax(billDate);
		if(orderNum == 0){
			return R.ok();
		}
		log.info("orderNum===="+orderNum);
		int num = 0;
		int forSize = 1;
		if(orderNum>1000){
			forSize = orderNum/1000;
		}
		log.info("forSize===="+forSize);
		for(int i=0;i<forSize;i++){
			success = reGalleryPlatDataMapper.insertReGalleryBillDataForGallery(processId,billDate,num,1000);
			num += 1000;
		}
		if(success>0){
			return R.ok();
		}else {
			return R.failed("订单支付通道流水同步失败");
		}
	}

	private R insertReGalleryPlatDataForGallery1(String processId,String billDate) throws InterruptedException {
		int success = 0;
		List<OrderLogGallery> galleryList = reGalleryPlatDataMapper.getGalleryRemark(billDate);
		//拆分为100条一组
		List<List<OrderLogGallery>> breakList = Lists.partition(galleryList,1000);
		for(int i=0;i<breakList.size();i++){
			List<ReGalleryPlatData> inserList = changeList(processId,billDate,breakList.get(i));
			success = reGalleryPlatDataMapper.insertReGalleryPlatDataForGalleryRemark(inserList);
			Thread.sleep(2000);
		}
		if(success>0){
			return R.ok();
		} else {
			return R.failed("通道分账结算域同步失败");
		}
	}

	private List<ReGalleryPlatData> changeList(String processId,String billDate,List<OrderLogGallery> galleryList){
		List<ReGalleryPlatData> returnList = new ArrayList<>();
		List<OrderLogGalleryRemark> list = new ArrayList<OrderLogGalleryRemark>();
		for(OrderLogGallery olg:galleryList){
			String remark = olg.getRemark().toString();
			list = JSONObject.parseArray(remark, OrderLogGalleryRemark.class);

			//拆分remark中的json，分别生成新的通道数据
			for(OrderLogGalleryRemark remark1:list){
				ReGalleryPlatData gplatData= new ReGalleryPlatData();
				gplatData.setProcessId(processId);
				gplatData.setBillDate(billDate);
				gplatData.setIsGalleryRe("Y");
				gplatData.setProductType("70");
				gplatData.setOrderId(olg.getOrderId());
				gplatData.setOrderType(olg.getOrderType());
				gplatData.setTxnStatus(olg.getTrxStatus());
				gplatData.setTrxPayTime(olg.getTrxPayTime());
				gplatData.setReconStatus("00");

				gplatData.setGalleryOrderId(remark1.getSplitTxSN());
				gplatData.setPayAmt(remark1.getSplitAmount());
				gplatData.setOriGalleryOrderId(olg.getGalleryOrderId());

				returnList.add(gplatData);
			}

		}
		return returnList;
	}

	@Override
	@Klock(keys = {"#billDate"})
	public R insertReGalleryPlatData(String processId, String billDate) throws InterruptedException{
		R r = insertReGalleryPlatDataForSplit(processId,billDate);
		R r1 = insertReGalleryPlatDataForGallery(processId,billDate);
		R r2 = insertReGalleryPlatDataForGallery1(processId,billDate);

		if(r.getCode()==0 && r1.getCode()==0 && r2.getCode()==0){
			return R.ok();
		} else {
			if(r.getMsg()!=null){
				galleryErrorMsg = galleryErrorMsg +","+r.getMsg();
			}
			if(r1.getMsg()!=null){
				galleryErrorMsg = galleryErrorMsg +","+r1.getMsg();
			}
			if(r2.getMsg()!=null){
				galleryErrorMsg = galleryErrorMsg +","+r2.getMsg();
			}
			galleryErrorMsg = galleryErrorMsg.substring(1,galleryErrorMsg.length());
			return R.failed(galleryErrorMsg);
		}
	}

	@Override
	public List<String> findPlatBillData(String processId) {
		return baseMapper.findPlatBillData(processId);
	}

	@Override
	public int updateBatchByGalleryId(List<ReGalleryPlatData> dataList) {
		return baseMapper.updateBatchByGalleryId(dataList);
	}

	/**
	 * 获取昨天日期
	 * @return
	 */
	/*private String billDay(){
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(new Date());
		calendar.add(Calendar.DATE,-1);
		Date date = calendar.getTime();
		String billDay = DateFormatUtils.format(date,"yyyyMMdd");
		return billDay;
	}*/
	public static void main(String[] args) {
		OrderLogGallery logGallery = new OrderLogGallery();
		logGallery.setOrderId("111222333");
		logGallery.setOrderType("00");
		logGallery.setAmt(new BigDecimal("100.00"));
		logGallery.setTrxStatus("3");
		logGallery.setRemark("[{\"splitTxSN\": \"524693239261822976\", \"splitAmount\": \"2.00\", \"splitUserID\": \"007441\", \"splitAccountNumber\": \"0001\"}, {\"splitTxSN\": \"524693239261822977\", \"splitAmount\": \"98.00\", \"splitUserID\": \"523587051950440449\"}]");
		OrderLogGallery logGallery1 = new OrderLogGallery();
		logGallery1.setOrderId("777888999");
		logGallery1.setOrderType("01");
		logGallery1.setAmt(new BigDecimal("200.00"));
		logGallery1.setTrxStatus("4");
		logGallery1.setRemark("[{\"splitTxSN\": \"524696869251579904\", \"splitAmount\": \"2.00\", \"splitUserID\": \"007441\", \"splitAccountNumber\": \"0001\"}, {\"splitTxSN\": \"524696869251579905\", \"splitAmount\": \"98.00\", \"splitUserID\": \"523587051950440449\"}]");

		List<OrderLogGallery> galleryList = new ArrayList<>();
		galleryList.add(logGallery);
		galleryList.add(logGallery1);

		List<ReGalleryPlatData> returnList = new ArrayList<>();
		List<OrderLogGalleryRemark> list = new ArrayList<OrderLogGalleryRemark>();
		for(OrderLogGallery olg:galleryList){
			String remark = olg.getRemark().toString();
			list = JSONObject.parseArray(remark, OrderLogGalleryRemark.class);
			for(OrderLogGalleryRemark remark1:list){
				ReGalleryPlatData gplatData= new ReGalleryPlatData();
				gplatData.setIsGalleryRe("Y");
				gplatData.setProductType("70");
				gplatData.setOrderId(olg.getOrderId());
				gplatData.setOrderType(olg.getOrderType());
				gplatData.setTxnStatus(olg.getTrxStatus());
				gplatData.setTrxPayTime(olg.getTrxPayTime());
				gplatData.setReconStatus("00");


				gplatData.setGalleryOrderId(remark1.getSplitTxSN());
				gplatData.setPayAmt(remark1.getSplitAmount());
				gplatData.setOriGalleryOrderId(olg.getGalleryOrderId());

				returnList.add(gplatData);
			}
			System.out.println(returnList);
		}


		/*List<Integer> lsit = Lists.newArrayList(1,2,3,4,5,6,7,8);
		List<List<Integer>> lsits = Lists.partition(lsit,3);
		System.out.println(lsits.size());*/
	}
}
