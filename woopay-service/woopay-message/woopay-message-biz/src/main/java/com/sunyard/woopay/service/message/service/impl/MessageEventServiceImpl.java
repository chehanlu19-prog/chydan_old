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


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kuye.chydan.service.message.dto.FailReasonPo;
import com.kuye.chydan.service.message.dto.MsgSendCountReqDto;
import com.sunyard.woopay.service.message.entity.MessageEvent;
import com.sunyard.woopay.service.message.mapper.MessageEventMapper;
import com.sunyard.woopay.service.message.service.MessageEventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 消息事件
 *
 * @author pigx code generator
 * @date 2022-01-10 08:59:58
 */
@Service
public class MessageEventServiceImpl extends ServiceImpl<MessageEventMapper, MessageEvent> implements MessageEventService {

	@Autowired
	private MessageEventMapper messageEventMapper;

	@Override
	public MessageEvent findOne(String eventId) {
		return messageEventMapper.findOneById(eventId);
	}

	@Override
	public int queryMsgTotal(MsgSendCountReqDto dto) {
		return messageEventMapper.queryMsgTotal(dto);
	}

	@Override
	public int queryWechatTotal(MsgSendCountReqDto dto) {
		return messageEventMapper.queryWechatTotal(dto);
	}

	@Override
	public List<FailReasonPo> smsFailReason(MsgSendCountReqDto dto) {
		return baseMapper.smsFailReason(dto);
	}

	@Override
	public List<FailReasonPo> wechatFailReason(MsgSendCountReqDto dto) {
		return baseMapper.wechatFailReason(dto);
	}

}
