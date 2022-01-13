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

package com.sunyard.woopay.credit.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 通知发送
 *
 * @author pigx code generator
 * @date 2021-11-19 16:52:25
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "通知发送")
public class SendNotifyReqDto implements Serializable {

    @ApiModelProperty(value="事件编号")
    private String eventId;

    @ApiModelProperty(value="事件参数")
    private EventParam eventParam;

    @ApiModelProperty(value="事件内容")
    private String eventContent;

    @Data
    public static class EventParam {
		@ApiModelProperty(value="目标地址")
		private String address;

		@ApiModelProperty(value="签名字段")
		private String signKey;

		@ApiModelProperty(value="加密字段")
		private String encryptKey;

		@ApiModelProperty(value="RSA密钥参数")
		private SignRSAParam signRSAParam;

		@ApiModelProperty(value="短信模板参数")
		private TemplateParam templateParam;

		@ApiModelProperty(value="微信相关参数")
		private WechatParam wechatParam;

	}

	@Data
	public static class SignRSAParam{
		@ApiModelProperty(value="我方私钥")
		private String ourPriKey;

		@ApiModelProperty(value="我方公钥")
		private String ourPubKey;

		@ApiModelProperty(value="接收方公钥")
		private String receiverPubKey;
	}

	@Data
	public static class TemplateParam{
		@ApiModelProperty(value="自定义参数1")
		private String A;

		@ApiModelProperty(value="自定义参数2")
		private String B;
	}

	@Data
	public static class WechatParam{
		@ApiModelProperty(value="小程序id")
		private String appId;

		@ApiModelProperty(value="用户唯一标识号")
		private String openId;

		@ApiModelProperty(value="小程序密钥")
		private String secret;
	}
}
