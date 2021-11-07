package com.sunyard.woopay.service.order.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "主订单信息")
public class OrdLogDto {

	@ApiModelProperty(value="主键id")
    private String id;
	@ApiModelProperty(value="业务系统编号")
    private String bizSysId;
	@ApiModelProperty(value="付款人用户号")
    private String bizUsrId;
	@ApiModelProperty(value="支付订单号")
    private String payOrdId;
	@ApiModelProperty(value="请求订单号")
    private String reqOrdId;
	@ApiModelProperty(value="业务类型")
    private String bizType;
	@ApiModelProperty(value="订单类型")
    private String ordType;
	@ApiModelProperty(value="结算类型")
    private String settleType;
	@ApiModelProperty(value="终端类型")
    private String terminalType;
	@ApiModelProperty(value="应用类型")
    private String appType;
	@ApiModelProperty(value="终端Ip")
    private String terminalIp;
	@ApiModelProperty(value="订单来源")
    private String ordSource;
	@ApiModelProperty(value="订单标题")
    private String subject;
	@ApiModelProperty(value="订单金额")
    private BigDecimal ordAmt;
	@ApiModelProperty(value="系统支付金额")
    private BigDecimal sysPayAmt;
	@ApiModelProperty(value="系统优惠金额")
    private BigDecimal sysDiscountAmt;
	@ApiModelProperty(value="通道支付金额")
    private BigDecimal channelPayAmt;
	@ApiModelProperty(value="通道优惠金额")
    private BigDecimal channelDiscountAmt;
	@ApiModelProperty(value="系统费项")
	private String feeType;
	@ApiModelProperty(value="订单手续费")
    private BigDecimal feeAmt;
	@ApiModelProperty(value="请求日期")
    private String reqDate;
	@ApiModelProperty(value="请求时间")
    private String reqTime;
	@ApiModelProperty(value="返回地址")
    private String returnUrl;
	@ApiModelProperty(value="通知地址")
    private String notifyUrl;
	@ApiModelProperty(value="中断地址")
    private String quitUrl;
	@ApiModelProperty(value="超时时间")
    private String overTime;
	@ApiModelProperty(value="最后支付时间")
    private String payEndTime;
	@ApiModelProperty(value="交易状态")
    private String txnStatus;
	@ApiModelProperty(value="已退款次数")
    private Integer refundCnt;
	@ApiModelProperty(value="已退款金额")
    private BigDecimal refundAmt;
	@ApiModelProperty(value="对账状态")
    private String chkStatus;
	@ApiModelProperty(value="对账日期")
    private String chkDate;
	@ApiModelProperty(value="记账状态")
    private String acctStatus;
	@ApiModelProperty(value="记账日期")
    private String acctDate;
	@ApiModelProperty(value="网关银行")
    private String gateBankId;
	@ApiModelProperty(value="备注")
    private String remark;
	@ApiModelProperty(value="创建日期")
    private String crtDate;
	@ApiModelProperty(value="创建时间")
    private Date crtTime;
	@ApiModelProperty(value="更新时间")
    private Date updTime;
	@ApiModelProperty(value="平台名称")
	private String platName;
}