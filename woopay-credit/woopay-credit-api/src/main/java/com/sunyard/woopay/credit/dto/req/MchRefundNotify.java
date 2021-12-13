package com.sunyard.woopay.credit.dto.req;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description:商户退款通知
 * @author: ali.lv
 * @create: 2021/12/9 7:14 下午
 **/
@Data
public class MchRefundNotify  /*implements FunderRequestContent<ResultRespDto>*/ {

	@ApiModelProperty("订单号")
	private String orderId;

	@ApiModelProperty("商户ID")
	private String merchantId;

	@ApiModelProperty("客户id")
	private String customerId;

	@ApiModelProperty("支付交易流水")
	private String galleryOrderId;

	@ApiModelProperty("放款金额")
	private String loanAmt;

	@ApiModelProperty("放款时间")
	private String transTime;

	@ApiModelProperty("币种")
	private String currency;

	@ApiModelProperty("已还款金额")
	private String repayAmt;

	@ApiModelProperty("已还款次数")
	private String repayNum;

	@ApiModelProperty("逾期金额")
	private String overdueAmt;

	@ApiModelProperty("退款金额")
	private String refundAmt;

	@ApiModelProperty("退款时间")
	private String refundTime;

	@TableField(typeHandler = JacksonTypeHandler.class)
	@ApiModelProperty("保留字段")
	private Object reserved;

	/*@Override
	public String getTxnCode() {
		return "4006";
	}

	@Override
	public String getUrl() {
		return "/funder/merchant/refund/notify";
	}

	@Override
	public Class<ResultRespDto> getResponseClass() {
		return null;
	}

	@Override
	public void validateParam() {
		IntoException.isEmpty("订单号",orderId);
		IntoException.isEmpty("商户ID",merchantId);
		IntoException.isEmpty("客户id",customerId);
		IntoException.isEmpty("支付交易流水",galleryOrderId);
		IntoException.isEmpty("放款金额",loanAmt);
		IntoException.isEmpty("放款时间",transTime);
		IntoException.isEmpty("币种",currency);
		IntoException.isEmpty("已还款金额",repayAmt);
		IntoException.isEmpty("已还款次数",repayNum);
		IntoException.isEmpty("逾期金额",overdueAmt);
		IntoException.isEmpty("退款金额",refundAmt);
		IntoException.isEmpty("退款时间",refundTime);
	}*/
}
