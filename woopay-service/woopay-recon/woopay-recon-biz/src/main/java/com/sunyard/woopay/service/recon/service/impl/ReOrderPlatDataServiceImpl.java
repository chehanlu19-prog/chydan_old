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

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.ReOrderPlatData;
import com.sunyard.woopay.data.entity.ReProcessDtlLog;
import com.sunyard.woopay.data.entity.ReProcessLog;
import com.sunyard.woopay.data.mapper.OrderLogPayMapper;
import com.sunyard.woopay.data.mapper.ReOrderPlatDataMapper;
import com.sunyard.woopay.service.recon.service.ReOrderPlatDataService;
import com.sunyard.woopay.service.recon.service.ReProcessDtlLogService;
import com.sunyard.woopay.service.recon.service.ReProcessLogService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.klock.annotation.Klock;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 平台订单数据表
 *
 * @author li.xiang
 * @date 2022-03-03 16:44:37
 */
@Slf4j
@Service
public class ReOrderPlatDataServiceImpl extends ServiceImpl<ReOrderPlatDataMapper, ReOrderPlatData> implements ReOrderPlatDataService {

	private String orderErrorMsg="";

	@Autowired
	private ReOrderPlatDataMapper reOrderPlatDataMapper;

	@Override
	public void removeReOrderPlatData(String billDate) {
		reOrderPlatDataMapper.removeReOrderPlatData(billDate);
	}

	//@Override
	private R insertReOrderPlatDataForOrder(String processId,String billDate) {
		int success = 0;
		int orderNum = reOrderPlatDataMapper.getOrderLogMax(billDate);
		if(orderNum == 0){
			return R.ok();
		}
		log.info("orderNum==="+orderNum);
		int num = 0;
		int forSize = 1;
		if(orderNum>1000){
			forSize = orderNum/1000;
		}
		log.info("forSize==="+forSize);
		for(int i=0;i<forSize;i++){
			success = reOrderPlatDataMapper.insertReOrderPlatDataForOrder(processId,billDate,num,1000);
			num += 1000;
		}
		//success = reOrderPlatDataMapper.insertReOrderPlatDataForOrder(processId,billDay,0,10);
		if(success>0){
			return R.ok();
		}else {
			return R.failed("支付订单流水同步失败");
		}
	}

	//@Override
	private R insertReOrderPlatDataForReFund(String processId,String billDate) {
		int success = 0;
		int orderNum = reOrderPlatDataMapper.getRefundMax(billDate);
		if(orderNum == 0){
			return R.ok();
		}
		log.info("orderNum==="+orderNum);
		int num = 0;
		int forSize = 1;
		if(orderNum>1000){
			forSize = orderNum/1000;
		}
		log.info("forSize==="+forSize);
		for(int i=0;i<forSize;i++){
			success = reOrderPlatDataMapper.insertReOrderPlatDataForReFund(processId,billDate,num,1000);
			num += 1000;
		}
		if(success>0){
			return R.ok();
		}else {
			return R.failed("退款订单流水同步失败");
		}
	}

	@Override
	@Klock(keys = {"#billDate"})
	public R insertReOrderPlatDate(String processId, String billDate) {
		R r = insertReOrderPlatDataForOrder(processId, billDate);
		R r1 = insertReOrderPlatDataForReFund(processId, billDate);

		if(r.getCode()==0 && r1.getCode()==0){
			return R.ok();
		} else {
			if(r.getMsg()!=null){
				orderErrorMsg = orderErrorMsg +","+r.getMsg();
			}
			if(r1.getMsg()!=null){
				orderErrorMsg = orderErrorMsg +","+r1.getMsg();
			}
			orderErrorMsg = orderErrorMsg.substring(1,orderErrorMsg.length());
			return R.failed(orderErrorMsg);
		}
	}

	public static void main(String[] args) {
		int max = 3025;
		int num = 0;
		int forSize = 1;
		if(max>1000){
			forSize = max/1000;
		}
		for(int i = 0;i<forSize;i++){
			System.out.println(num);
			num += 1000+i;
			//System.out.println(num);
		}
	}
}
