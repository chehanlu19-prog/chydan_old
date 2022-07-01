package com.sunyard.woopay.service.order.dto.req;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.order.exception.OrderException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description:更新订单信息DTO
 * @Auther: li.xiang
 * @create: 2021/11/29
 */
@Data
@ApiModel
public class PayOrderUpdateReqDto implements BaseReqContentDto {
	/**
	 * 订单编号
	 */
	@ApiModelProperty(value="订单编号")
	private String orderId;
	/**
	 * 支付场景
	 */
	@ApiModelProperty(value="支付场景")
	private String bizScenes;
	/**
	 * 支付类型
	 */
	@ApiModelProperty(value="支付类型")
	private String bizType;
	/**
	 * 客户编号
	 */
	@ApiModelProperty(value="客户编号")
	private String customerId;
	/**
	 * 客户名称
	 */
	@ApiModelProperty(value="客户名称")
	private String customerName;
	/**
	 * 商户收款账簿号
	 */
	@ApiModelProperty(value="商户收款账簿号")
	private String inAcctNo;
	/**
	 * 商户编号
	 */
	@ApiModelProperty(value = "商户编号")
	private String merchantId;
	/**
	 * 商户名称
	 */
	@ApiModelProperty(value = "商户名称")
	private String merchantName;
	/**
	 * 资金方编号
	 */
	@ApiModelProperty(value="资金方编号")
	private String funderId;
	/**
	 * 资金方名称
	 */
	@ApiModelProperty(value="资金方名称")
	private String funderName;
	/**
	 * 支付方式
	 */
	@ApiModelProperty(value = "支付方式")
	private String payMethId;
	/**
	 * 支付通道编号
	 */
	@ApiModelProperty(value="支付通道编号")
	private String galleryId;
	/**
	 * 订单总金额
	 */
	@ApiModelProperty(value="订单总金额")
	private BigDecimal orderSumAmt;
	/**
	 * 订单应付金额
	 */
	@ApiModelProperty(value="订单应付金额")
	private BigDecimal orderPayAmt;
	/**
	 * 订单实付金额
	 */
	@ApiModelProperty(value="订单实付金额")
	private BigDecimal payAmt;
	/**
	 * 总订单调整金额
	 */
	@ApiModelProperty(value="总订单调整金额")
	private BigDecimal orderSumAjustAmt;
	/**
	 * 当前订单调整金额
	 */
	@ApiModelProperty(value="当前订单调整金额")
	private BigDecimal orderPayAjustAmt;
	/**
	 * 分期规则编号
	 */
	@ApiModelProperty(value="分期规则编号")
	private String ruleId;
	/**
	 * 平台手续费
	 */
	@ApiModelProperty(value="平台手续费")
	private BigDecimal platFeeAmt;
	/**
	 * 渠道手续费
	 */
	@ApiModelProperty(value="渠道手续费")
	private BigDecimal galleryFeeAmt;
	/**
	 * 退款备付金
	 */
	@ApiModelProperty(value="退款备付金")
	private BigDecimal refundPreAmt;
	/**
	 * 商家到账金额
	 */
	@ApiModelProperty(value="商家到账金额")
	private BigDecimal merchantActualAmt;
	/**
	 * 资金方垫资金额
	 */
	@ApiModelProperty(value="资金方垫资金额")
	private BigDecimal funderPayAmt;
	/**
	 * 资金方垫资状态
	 */
	@ApiModelProperty(value="资金方垫资状态")
	private String funderPayStatus;
	/**
	 * 订单状态
	 */
	@ApiModelProperty(value="订单状态")
	private String orderStatus;
	/**
	 * 订单状态备注
	 */
	@ApiModelProperty(value="订单状态备注")
	private String orderStatusDesc;
	/**
	 * 返回码
	 */
	@ApiModelProperty(value="返回码")
	private String respCode;
	/**
	 * 返回描述
	 */
	@ApiModelProperty(value="返回描述")
	private String respMsg;
	/**
	 * 对账状态
	 */
	@ApiModelProperty(value="对账状态")
	private String reconStatus;
	/**
	 * 对账日期
	 */
	@ApiModelProperty(value="对账日期")
	private String reconDate;
	/**
	 * 订单超时时间
	 */
	@ApiModelProperty(value="订单超时时间")
	private String payOrderOvertime;
	/**
	 * 还款源订单号
	 */
	@ApiModelProperty(value="还款源订单号")
	private String repayOriOrderId;
	/**
	 * 借据号
	 */
	@ApiModelProperty(value="借据号")
	private String iouId;
	/**
	 * 还款计划编号
	 */
	@ApiModelProperty(value="还款计划编号")
	private String repayPlanId;
	/**
	 * 还款状态
	 */
	@ApiModelProperty(value="还款状态")
	private String repayStatus;
	/**
	 * 借据生成处理状态
	 */
	@ApiModelProperty(value="借据生成处理状态")
	private String iouCreateStatus;
	/**
	 * 落款处理状态
	 */
	@ApiModelProperty(value="落款处理状态")
	private String chargeOffStatus;
	/**
	 * 额度更新状态
	 */
	@ApiModelProperty(value="额度更新状态")
	private String quotaUpdateStatus;

	/**
	 * 设备信息
	 */
	@ApiModelProperty(value = "设备信息")
	private String devcInfo;

	/**
	 * 分期信息
	 */
	@ApiModelProperty(value = "分期信息")
	private String stageInfo;

	/**
	 * 借款总金额
	 */
	@ApiModelProperty(value = "借款总金额")
	private BigDecimal iouSumAmt;

	/**
	 * 支用状态
	 */
	@ApiModelProperty(value = "支用状态")
	private String riskSpendStatus;
	@Override
	public void validateParam() {
		if(StringUtils.isEmpty(orderId)){
			throw OrderException.ORDER_ID_NO_DATA;
		}

	}

}
