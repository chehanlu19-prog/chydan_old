package com.sunyard.woopay.credit.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @description: 向资方申请放款
 * @author: ali.lv
 * @create: 2021/12/8 10:15 上午
 **/
@Data
public class FunderLoanReqDto {

	@ApiModelProperty("用户id")
	private String customerId;

	@ApiModelProperty("业务渠道")
	private String bizChannel;

	@ApiModelProperty("业务场景")
	private String bizScenes;

	@ApiModelProperty("ip及其他设备信息")
	private AntifraudDataDto devcInfo;

	@ApiModelProperty("订单信息")
	private OrderInfoDto orderInfo;

	@ApiModelProperty("借款金额")
	private BigDecimal borrowAmt;

	@ApiModelProperty("币种")
	private String currency;

	@ApiModelProperty("场景信息")
	private ScenesInfoDto scenesInfo;

	@ApiModelProperty("保留字段")
	private Object reserved;

	@Data
	public static class OrderInfoDto {
		@ApiModelProperty("订单标题")
		private String subject;

		@ApiModelProperty("商户ID")
		private String merchantId;

		@ApiModelProperty("订单总金额")
		private String sumAmt;

		@ApiModelProperty("订单创建时间")
		private String createdTime;
	}

	@Data
	public static class ScenesInfoDto {
		@ApiModelProperty("门店编号")
		private String storeId;

		@ApiModelProperty("门店名称")
		private String storeName;
	}
}
