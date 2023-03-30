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
package com.sunyard.woopay.service.core.service.impl;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.core.dto.req.RepayRemindPopupDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.data.entity.CoreUserEventLog;
import com.sunyard.woopay.data.mapper.CoreUserEventLogMapper;
import com.sunyard.woopay.service.core.service.CoreUserEventLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 用户事件表
 *
 * @author pigx code generator
 * @date 2023-03-29 16:33:07
 */
@Service
@Slf4j
public class CoreUserEventLogServiceImpl extends ServiceImpl<CoreUserEventLogMapper, CoreUserEventLog> implements CoreUserEventLogService {

	@Value("${repayRemindDate}")
	private Integer repayRemindDate;

	@Override
	public SingleResponse repayRemindPopup(RepayRemindPopupDto reqDto) {
		CoreUserEventLog coreUserEventLog =  super.getOne(Wrappers.lambdaQuery(CoreUserEventLog.class)
				.eq(StringUtils.isNotBlank(reqDto.getCustomerId()),CoreUserEventLog::getCustomerId,reqDto.getCustomerId())
				.eq(StringUtils.isNotBlank(reqDto.getOpenId()),CoreUserEventLog::getOpenId,reqDto.getOpenId())
				.eq(StringUtils.isNotBlank(reqDto.getEventType()),CoreUserEventLog::getEventType,reqDto.getEventType())
		);
		if(null == coreUserEventLog){
			log.info("该用户{}还未触发过还款提醒点击事件,新增事件",reqDto.getCustomerId());
			CoreUserEventLog insertEvent = new CoreUserEventLog();
			BeanUtils.copyProperties(reqDto,insertEvent);
			insertEvent.setTiggerTime(LocalDateTime.now());
			super.save(insertEvent);
			return SingleResponse.buildFailure("EVENT_NOT_EXIST","未触发过还款提醒点击事件");
		}else{
			if(coreUserEventLog.getTiggerTime().toLocalDate().plusDays(repayRemindDate).isAfter(LocalDateTime.now().toLocalDate())){
				log.info("该用户{}{}天内已触发还款提醒点击事件",reqDto.getCustomerId(),repayRemindDate);
				return SingleResponse.buildFailure("EVENT_ALTEADY_EXIST","该用户90天内已触发还款提醒点击事件");
			}else{
				log.info("该用户{}天内未触发点击事件，更新点击事件时间");
				CoreUserEventLog updateEvent = new CoreUserEventLog();
				updateEvent.setId(coreUserEventLog.getId());
				updateEvent.setTiggerTime(LocalDateTime.now());
				super.updateById(updateEvent);
				return SingleResponse.buildSuccess(null);
			}
		}
	}
}
