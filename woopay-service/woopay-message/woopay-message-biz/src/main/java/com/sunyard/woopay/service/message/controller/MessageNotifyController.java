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

package com.sunyard.woopay.service.message.controller;

import com.alibaba.fastjson.JSON;
import com.kuye.chydan.service.message.dto.MessageNotifyReqDto;
import com.kuye.chydan.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.message.manager.MessageNotifyManager;
import com.sunyard.woopay.service.message.manager.MessageSendCountManager;
import com.sunyard.woopay.service.message.manager.MessageStatusManager;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * 消息事件通知任务
 *
 * @author pigx code generator
 * @date 2021-04-08 20:14:47
 */
@RestController
@AllArgsConstructor
@Slf4j
@RequestMapping("/message")
@Api(value = "message", tags = "消息事件通知任务管理")
public class MessageNotifyController {

    private final MessageNotifyManager messageNotifyManager;

	@Autowired
	private MessageStatusManager messageStatusManager;

	@Autowired
	private MessageSendCountManager messageFailManager;

    /**
     * 发布消息
     *
     * @param messageNotifyRequest 消息事件通知请求
     * @return R 消息中心响应结果
     */
    @ApiOperation(value = "发布消息", notes = "发布消息通知任务")
    @PostMapping("/notify/sendNotify")
    @Inner(value = false)
    public R sendNotify(@RequestBody MessageNotifyRequestDto messageNotifyRequest) {
        return R.ok(messageNotifyManager.postMessage(messageNotifyRequest));
    }

	@ApiOperation(value = "短信平台通知拆蛋⽅短信通知结果", notes = "短信平台通知拆蛋⽅短信通知结果")
	@PostMapping("/status/notify/inner")
	@Inner(value = false)
	public R getMessageStatus(@RequestBody MessageNotifyReqDto reqDto) {
		log.info("短信平台通知,同步结果：{}", JSON.toJSONString(reqDto));
		return messageStatusManager.messageNotifyStatus(reqDto);
	}

	@PostMapping("/test")
	@Inner(value = false)
	public void test() {
		messageFailManager.msgSendCount();
	}

}
