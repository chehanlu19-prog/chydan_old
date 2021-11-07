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
@ApiModel(value = "商户线上支付订单请求参数")
public class MchOrdOnlinePayLogDto {
	@ApiModelProperty(value="主键id")
    private String id;
	@ApiModelProperty(value="业务系统编号")
    private String bizSysId;
	@ApiModelProperty(value="商户请求订单号")
    private String mchOrdId;//商户请求订单号
	@ApiModelProperty(value="付款方用户号")
    private String bizUsrId;//付款人用户号
	@ApiModelProperty(value="收款方用户号")
	private String merchantId;//收款方用户号
	@ApiModelProperty(value="订单金额")
    private BigDecimal ordAmt;
	@ApiModelProperty(value="商户手续费")
    private BigDecimal feeAmt;
	@ApiModelProperty(value="交易状态")
    private String txnStatus;
	@ApiModelProperty(value="网关银行")
    private String gateBankId;
	@ApiModelProperty(value="支付渠道编号")
    private String gateChnId;
	@ApiModelProperty(value="渠道成本")
    private BigDecimal chnCost;
	@ApiModelProperty(value="已退款次数")
    private Integer refCnt;
	@ApiModelProperty(value="已退款金额")
    private BigDecimal refAmt;
	@ApiModelProperty(value="对账状态")
    private String chkStatus;
	@ApiModelProperty(value="对账日期")
    private String chkDate;
	@ApiModelProperty(value="结算状态")
    private String settleStatus;
	@ApiModelProperty(value="结算日期")
    private String settleDate;
	@ApiModelProperty(value="备注")
    private String remark;
	@ApiModelProperty(value="上游返回日期")
    private String backDate;
	@ApiModelProperty(value="上游返回流水号")
    private String backSeqId;
	@ApiModelProperty(value="返回码")
    private String respCode;
	@ApiModelProperty(value="返回信息")
    private String respMsg;
	@ApiModelProperty(value="创建日期")
    private String crtDate;
	@ApiModelProperty(value="创建时间")
    private Date crtTime;
	@ApiModelProperty(value="更新时间")
    private Date updTime;
}