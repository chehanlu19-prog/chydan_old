package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author wd
 * @program: woopay
 * @description: 订单子单信息类
 * @date 2021-03-02 15:16:24
 */
@Data
@ApiModel(value = "子订单基本信息")
public class SubOrder {

	/**
	 * 收款方用户号
	 */
	@ApiModelProperty(value="收款方用户号")
	private String sellerId;

	/**
	 * 商户订单号
	 */
	@ApiModelProperty(value="商户订单号")
	private String mchOrdId;

	/**
	 * 商户订单金额
	 */
	@ApiModelProperty(value="商户订单金额")
	private BigDecimal ordAmt;

	/**
	 * 商品描述信息
	 */
	@ApiModelProperty(value="商品描述信息")
	private String description;

	/**
	 * 备注数据
	 */
	@ApiModelProperty(value="备注数据")
	private String remark;

	/**
	 * 结算状态
	 */
	@ApiModelProperty(value="结算状态")
	private String settleStatus;

	/**
	 * 商户退款次数
	 */
	@ApiModelProperty(value="商户退款次数")
	private int mchRefCnt;

	/**
	 * 商户退款金额
	 */
	@ApiModelProperty(value="商户退款金额")
	private BigDecimal mchRefAmt;

}
