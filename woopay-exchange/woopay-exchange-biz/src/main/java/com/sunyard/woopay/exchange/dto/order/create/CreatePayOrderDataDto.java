package com.sunyard.woopay.exchange.dto.order.create;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zyf
 * @program: woopay
 * @description: 支付订单预创建-响应信息中url的data信息
 * @date 2021-11-22 11:09:01
 */
@Data
@ApiModel(value = "响应信息中url的data信")
public class CreatePayOrderDataDto {

	/**
	 * 平台订单号
	 */
	@ApiModelProperty(value="平台订单号")
	private String orderId;

	/**
	 * 外部订单号
	 */
	@ApiModelProperty(value="外部订单号")
	private String outOrderId;

	/**
	 * 商户编号
	 */
	@ApiModelProperty(value="商户编号")
	private String merchantId;

	/**
	 * 商户名称
	 */
	@ApiModelProperty(value="商户名称")
	private String merchantName;

	/**
	 * 通道编号
	 */
	@ApiModelProperty(value="通道编号")
	private String galleryId;

	/**
	 * 授信额度
	 */
	@ApiModelProperty(value="授信额度")
	private String defaultQuota;

	/**
	 * 可用额度
	 */
	@ApiModelProperty(value="可用额度")
	private String usableQuota;

	/**
	 * 是否可分期
	 */
	@ApiModelProperty(value="是否可分期")
	private String canStage;

	/**
	 * 描述
	 */
	@ApiModelProperty(value="描述")
	private String msg;

	/**
	 * token
	 */
	@ApiModelProperty(value="token")
	private String token;

	private String orderAmt;


}
