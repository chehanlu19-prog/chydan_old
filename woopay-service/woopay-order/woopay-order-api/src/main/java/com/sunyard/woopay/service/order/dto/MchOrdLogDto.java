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
@ApiModel(value = "商户订单请求参数")
public class MchOrdLogDto {

	@ApiModelProperty(value="主键id")
    private String id;
	@ApiModelProperty(value="业务系统编号")
    private String bizSysId;
	@ApiModelProperty(value="主单支付订单号")
    private String masterOrdId;
	@ApiModelProperty(value="商户号")
    private String mchOrdId;
	@ApiModelProperty(value="付款人用户号")
    private String bizUsrId;
	@ApiModelProperty(value="费项")
	private String feeType;
	@ApiModelProperty(value="订单金额")
    private BigDecimal ordAmt;
	@ApiModelProperty(value="订单描述")
    private String description;
	@ApiModelProperty(value="商户手续费")
    private BigDecimal feeAmt;
	@ApiModelProperty(value="请求日期")
    private String reqDate;
	@ApiModelProperty(value="请求时间")
    private String reqTime;
	@ApiModelProperty(value="超时时间")
    private String overTime;
	@ApiModelProperty(value="支付截至时间")
    private String payEndTime;
	@ApiModelProperty(value="交易状态")
    private String txnStatus;
	@ApiModelProperty(value="网关银行")
    private String gateBankId;
	@ApiModelProperty(value="支付渠道")
    private String gateChnId;
	@ApiModelProperty(value="渠道成本")
    private BigDecimal chnCost;
	@ApiModelProperty(value="已退款次数")
    private Integer refCnt;
	@ApiModelProperty(value="已退款金额")
    private BigDecimal refAmt;
	@ApiModelProperty(value="收款方用户号")
    private String sellerId;
	@ApiModelProperty(value="结算状态")
    private String settleStatus;
	@ApiModelProperty(value="结算账户")
    private String settlePayAcct;
	@ApiModelProperty(value="支付账号")
    private String settleRecvAcct;
	@ApiModelProperty(value="收款账号")
    private String acctStatus;
	@ApiModelProperty(value="结算日期")
    private String settleDate;
	@ApiModelProperty(value="账户日期")
    private String acctDate;
	@ApiModelProperty(value="对账状态")
    private String chkStatus;
	@ApiModelProperty(value="对账日期")
    private String chkDate;
	@ApiModelProperty(value="备注")
    private String remark;
	@ApiModelProperty(value="响应码")
    private String respCode;
	@ApiModelProperty(value="响应信息")
    private String respMsg;
	@ApiModelProperty(value="创建日期")
    private String crtDate;
	@ApiModelProperty(value="创建时间")
    private Date crtTime;
	@ApiModelProperty(value="更新时间")
    private Date updTime;

}