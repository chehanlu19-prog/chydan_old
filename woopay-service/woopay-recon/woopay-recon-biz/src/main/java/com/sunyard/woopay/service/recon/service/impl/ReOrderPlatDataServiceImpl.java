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
import org.apache.commons.lang.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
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
@Service
public class ReOrderPlatDataServiceImpl extends ServiceImpl<ReOrderPlatDataMapper, ReOrderPlatData> implements ReOrderPlatDataService {

	@Autowired
	private ReProcessLogService reProcessLogService;

	@Autowired
	private ReProcessDtlLogService reProcessDtlLogService;

	private OrderLogPayMapper orderLogPay;

	@Autowired
	private ReOrderPlatDataMapper reOrderPlatDataMapper;



	@Override
	public String DataSynchronization() {


		return null;
	}

	@Override
	public String DataSynchronizationBatch(List billDate) {


		return null;
	}

	@Override
	public void removeReOrderPlatData(String billDate) {
		reOrderPlatDataMapper.removeReOrderPlatData(billDate);
	}

	@Override
	public R insertReOrderPlatDataForOrder(String processId) {
		int success = 0;
		int orderNum = reOrderPlatDataMapper.getOrderLogMax();
		int num = 0;
		int forSize = 1;
		if(orderNum>1000){
			forSize = orderNum/1000;
		}
		String billDay = billDay();
		for(int i=0;i>forSize;i++){
			success = reOrderPlatDataMapper.insertReOrderPlatDataForOrder(processId,billDay,num,1000);
			num = 1000;
		}
		//success = reOrderPlatDataMapper.insertReOrderPlatDataForOrder(processId,billDay,0,10);
		if(success>0){
			return R.ok();
		}else {
			return R.failed("支付订单流水同步失败");
		}
	}

	@Override
	public R insertReOrderPlatDataForReFund(String processId) {
		int success = 0;
		int orderNum = reOrderPlatDataMapper.getOrderLogMax();
		int num = 0;
		int forSize = 1;
		if(orderNum>1000){
			forSize = orderNum/1000;
		}
		String billDay = billDay();
		for(int i=0;i>forSize;i++){
			success = reOrderPlatDataMapper.insertReOrderPlatDataForReFund(processId,billDay,num,1000);
			num += 1000;
		}
		if(success>0){
			return R.ok();
		}else {
			return R.failed("退款订单流水同步失败");
		}
	}

	/**
	 * 获取昨天日期
	 * @return
	 */
	private String billDay(){
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(new Date());
		calendar.add(Calendar.DATE,-1);
		Date date = calendar.getTime();
		String billDay = DateFormatUtils.format(date,"yyyyMMdd");
		return billDay;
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
