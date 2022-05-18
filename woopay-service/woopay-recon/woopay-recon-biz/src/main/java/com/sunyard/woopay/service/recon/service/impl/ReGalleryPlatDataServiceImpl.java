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
import com.sunyard.woopay.common.core.constant.enums.ReconProcessStatusEnum;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.ReconBizDealError;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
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
		reGalleryPlatDataMapper.removeReGalleryPlatData(billDate);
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
			success = reGalleryPlatDataMapper.insertReGalleryPlatDataForSplit(processId,billDate,num,1000);
			num += 1000;
		}
		if(success>0){
			return R.ok();
		}else {
			return R.failed("分账流水同步失败");
		}
	}

	private R insertReGalleryPlatDataForSplit1(String processId,String billDate){
		int success = 0;
		int orderNum = reGalleryPlatDataMapper.getSplitMax1(billDate);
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
			success = reGalleryPlatDataMapper.insertReGalleryPlatDataForSplit1(processId,billDate,num,1000);
			num += 1000;
		}
		if(success>0){
			return R.ok();
		}else {
			return R.failed("订单对账分账数据同步失败");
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
			success = reGalleryPlatDataMapper.insertReGalleryPlatDataForGallery(processId,billDate,num,1000);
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
		if(galleryList.size() == 0){
			return R.ok();
		}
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
				gplatData.setGalleryId(olg.getGalleryId());
				gplatData.setProcessId(processId);
				gplatData.setBillDate(billDate);
				if("01".equals(olg.getOrderType())){
					gplatData.setIsGalleryRe("N");
				} else {
					gplatData.setIsGalleryRe("Y");
				}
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
	public R insertReGalleryPlatData(String processId, String billDate) throws Exception{
		try {
			R r = insertReGalleryPlatDataForSplit(processId, billDate);
			R r3 = insertReGalleryPlatDataForSplit1(processId, billDate);
			R r1 = insertReGalleryPlatDataForGallery(processId, billDate);
			R r2 = insertReGalleryPlatDataForGallery1(processId, billDate);

			if (r.getCode() == 0 && r1.getCode() == 0 && r2.getCode() == 0 && r3.getCode() == 0) {
				return R.ok();
			} else {
				if (r.getMsg() != null) {
					galleryErrorMsg = galleryErrorMsg + "," + r.getMsg();
				}
				if (r1.getMsg() != null) {
					galleryErrorMsg = galleryErrorMsg + "," + r1.getMsg();
				}
				if (r2.getMsg() != null) {
					galleryErrorMsg = galleryErrorMsg + "," + r2.getMsg();
				}
				if (r3.getMsg() != null) {
					galleryErrorMsg = galleryErrorMsg + "," + r3.getMsg();
				}
				galleryErrorMsg = galleryErrorMsg.substring(1, galleryErrorMsg.length());
				return R.failed(galleryErrorMsg);
			}
		} catch (Exception e){
			log.error("通道数据同步失败，业务处理失败：", e);
			throw new BusinessProcessFailException(ReconBizDealError.RE_GALLERY_DATA_FAILD);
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

	@Override
	public int updateBatchFaildByGalleryId(List<ReGalleryPlatData> dataList) {
		return baseMapper.updateBatchFaildByGalleryId(dataList);
	}

	@Override
	public int updateReconStatusInitial(String processId, String galleryId) {
		return baseMapper.updateReconStatusInitial(processId,galleryId);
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

}
