package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description 场景信息
 * @Author : diao.w
 * @Date : 2021/1/19 14:23
 * @Version : 1.0
 */
@Data
@ApiModel(value = "场景信息")
public class SceneInfoDto {

	/**
	 * 业务类型 ONLINE-线上支付
	 */
	@ApiModelProperty(value="业务类型")
	private String bizType;

	/**
	 * 终端类型
	 * PC-电脑
	 * MP-手机
	 * PAD-平板电脑
	 */
	@ApiModelProperty(value="终端类型")
	private String terminalType;

	/**
	 * 应用类型
	 * 01-APP
	 * 02-公众号
	 * 03-小程序
	 * 04-生活号
	 * 05-网页
	 */
	@ApiModelProperty(value="应用类型")
	private String appType;

	/**
	 * 结算类型
	 * D-担保交易(默认)
	 * C-即时到账
	 */
	@ApiModelProperty(value="结算类型")
	private String settleType;

	/**
	 * 终端IP
	 */
	@ApiModelProperty(value="终端IP")
	private String terninalIp;
}
