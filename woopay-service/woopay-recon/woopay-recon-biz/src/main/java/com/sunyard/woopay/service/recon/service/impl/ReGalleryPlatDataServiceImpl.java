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

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.ReGalleryPlatData;
import com.sunyard.woopay.data.mapper.ReGalleryBillDataMapper;
import com.sunyard.woopay.data.mapper.ReGalleryPlatDataMapper;
import com.sunyard.woopay.service.recon.service.ReGalleryPlatDataService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * 平台通道数据表
 *
 * @author li.xiang
 * @date 2022-03-03 16:44:37
 */
@Slf4j
@Service
public class ReGalleryPlatDataServiceImpl extends ServiceImpl<ReGalleryPlatDataMapper, ReGalleryPlatData> implements ReGalleryPlatDataService {

	@Autowired
	private ReGalleryPlatDataMapper reGalleryPlatDataMapper;

	@Override
	public void removeReGalleryPlatData(String billDate) {
		reGalleryPlatDataMapper.removeReGalleryBillData(billDate);
	}

	@Override
	public R insertReGalleryPlatDataForSplit(String processId,String billDate) {
		int success = 0;
		int orderNum = reGalleryPlatDataMapper.getSplitMax(billDate);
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
			return R.failed("订单支付通道流水同步失败");
		}
	}

	@Override
	public R insertReGalleryPlatDataForGallery(String processId,String billDate) {
		int success = 0;
		int orderNum = reGalleryPlatDataMapper.getGalleryMax(billDate);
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
			return R.failed("分账流水同步失败");
		}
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
