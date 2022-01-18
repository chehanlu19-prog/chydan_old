package com.sunyard.woopay.service.message.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author wd
 * @program: woopay
 * @description: 微信通知参数
 * @date 2022-01-10 13:52:09
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "微信通知参数")
public class WechatParam implements Serializable{

	@ApiModelProperty(value="小程序id")
	private String appId;

	@ApiModelProperty(value="用户唯一标识号")
	private String openId;

	@ApiModelProperty(value="小程序密钥")
	private String secret;

	@ApiModelProperty(value="模板id")
	private String templateId;
}
