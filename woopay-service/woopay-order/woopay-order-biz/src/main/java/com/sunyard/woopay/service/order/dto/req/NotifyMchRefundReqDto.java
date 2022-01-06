package com.sunyard.woopay.service.order.dto.req;

import com.sunyard.woopay.service.order.sendMerchant.FunderRequestContent;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description:通知商户支付结果dto
 * @Auther: li.xiang
 * @create: 2022/1/6
 */
@Data
@ApiModel
public class NotifyMchRefundReqDto implements FunderRequestContent {

	@ApiModelProperty("外部退款订单号")
	private String outRfndOrdId;

	@ApiModelProperty("平台退款订单号")
	private String rfndOrdId;

	@ApiModelProperty("来源")
	private String source;

	@ApiModelProperty("操作者编号")
	private String operatorId;

	@ApiModelProperty("操作者名称")
	private String operatorName;

	@ApiModelProperty("退款原因")
	private String reason;

	@ApiModelProperty("退款订单创建时间")
	private String createdTime;

	@ApiModelProperty("用户实际已支付金额")
	private String customerPayAmt;

	@ApiModelProperty("用户实际已退款金额")
	private String customerRefundedAmt;

	@ApiModelProperty("商家退款金额")
	private String applyAmt;

	@ApiModelProperty("已完成商家退款金额")
	private String refundedAmt;

	@ApiModelProperty("退款完成时间")
	private String finishedTime;

	@ApiModelProperty("订单状态")
	private String orderStatus;

	@ApiModelProperty("账单日期")
	private String billDate;


	@Override
	public String getTxnCode() {
		return "2009";
	}

	@Override
	public String getUrl() {
		return "";
	}

	@Override
	public Class getResponseClass() {
		return null;
	}

	@Override
	public void validateParam() {
	}
}
