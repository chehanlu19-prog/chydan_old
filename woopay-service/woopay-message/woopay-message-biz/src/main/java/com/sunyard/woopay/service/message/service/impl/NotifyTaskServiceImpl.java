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
package com.sunyard.woopay.service.message.service.impl;


import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kuye.chydan.service.message.dto.MessageEventDto;
import com.kuye.chydan.service.message.dto.MessageNotifyDto;
import com.kuye.chydan.service.message.dto.MessageNotifyRequestDto;
import com.kuye.chydan.service.message.dto.NotifyTaskDto;
import com.sunyard.woopay.service.message.config.MessageNotifyMQConfig;
import com.sunyard.woopay.service.message.config.SendMessageQueryConfig;
import com.sunyard.woopay.service.message.entity.MessageEvent;
import com.sunyard.woopay.service.message.entity.NotifyTask;
import com.sunyard.woopay.service.message.enums.TaskDealResultEnum;
import com.sunyard.woopay.service.message.mapper.NotifyTaskMapper;
import com.sunyard.woopay.service.message.rabbitMq.servcie.RabbitService;
import com.sunyard.woopay.service.message.service.NotifyTaskService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 消息事件通知任务
 *
 * @author pigx code generator
 * @date 2022-01-10 08:59:58
 */
@Service
public class NotifyTaskServiceImpl extends ServiceImpl<NotifyTaskMapper, NotifyTask> implements NotifyTaskService {

	@Autowired
	private RabbitService rabbitService;

	@Autowired
	private MessageNotifyMQConfig mqExchangeConfig;

	@Autowired
	private SendMessageQueryConfig config;

	@Async
	@Override
	public void execute(NotifyTask task, MessageEvent messageEvent, MessageNotifyRequestDto messageNotifyRequestDto) {

		NotifyTaskDto notifyTask = new NotifyTaskDto();
		BeanUtils.copyProperties(task,notifyTask);
		MessageEventDto messageEventDto = new MessageEventDto();
		BeanUtils.copyProperties(messageEvent,messageEventDto);
		MessageNotifyDto messageNotify = new MessageNotifyDto(notifyTask, messageEventDto,messageNotifyRequestDto);
		String messageContent = JSONUtil.toJsonStr(messageNotify);
        //发送通知消息
		rabbitService.sendMsgDelay(mqExchangeConfig.getExchangeName(), config.getRouteKey(), messageContent, 0);
		// 更新任务状态(消息进入队列)
		task.setResult(TaskDealResultEnum.EXECUTETING.getCode());
		task.setMsg(TaskDealResultEnum.EXECUTETING.getMsg());
		this.updateById(task);
	}
}
