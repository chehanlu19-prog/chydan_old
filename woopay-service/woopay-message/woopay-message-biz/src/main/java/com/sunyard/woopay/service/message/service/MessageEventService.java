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

package com.sunyard.woopay.service.message.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.kuye.chydan.service.message.dto.FailReasonPo;
import com.kuye.chydan.service.message.dto.MsgSendCountReqDto;
import com.sunyard.woopay.service.message.entity.MessageEvent;

import java.util.List;

/**
 * 消息事件
 *
 * @author pigx code generator
 * @date 2022-01-10 08:59:58
 */
public interface MessageEventService extends IService<MessageEvent> {

	MessageEvent findOne(String eventId);

	int queryMsgTotal(MsgSendCountReqDto dto);
	int queryWechatTotal(MsgSendCountReqDto dto);

	List<FailReasonPo> smsFailReason(MsgSendCountReqDto dto);
	List<FailReasonPo> wechatFailReason(MsgSendCountReqDto dto);
}
