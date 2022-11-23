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

package com.sunyard.woopay.service.message.mapper;

import com.kuye.chydan.service.message.dto.FailReasonPo;
import com.kuye.chydan.service.message.dto.MsgSendCountReqDto;
import com.sunyard.woopay.common.data.datascope.WoopayBaseMapper;
import com.sunyard.woopay.service.message.entity.MessageEvent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 消息事件
 *
 * @author pigx code generator
 * @date 2022-01-10 08:59:58
 */
@Mapper
public interface MessageEventMapper extends WoopayBaseMapper<MessageEvent> {

	MessageEvent findOneById(String eventId);

	int queryMsgTotal(@Param("query") MsgSendCountReqDto dto);
	int queryWechatTotal(@Param("query") MsgSendCountReqDto dto);

	List<FailReasonPo> smsFailReason(@Param("query") MsgSendCountReqDto dto);
	List<FailReasonPo> wechatFailReason(@Param("query") MsgSendCountReqDto dto);

}
