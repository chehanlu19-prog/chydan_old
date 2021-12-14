package com.sunyard.woopay.credit.dto.req;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @description:放款通知
 * @author: ali.lv
 * @create: 2021/12/9 4:36 下午
 **/
@Data
public class CustLoanNotify /*implements FunderRequestContent<ResultRespDto>*/ {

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

	@ApiModelProperty("交易时间")
	private String transTime;

	@ApiModelProperty("还款计划列表")
	private List<RepayPlanListDto> repayPlanList;

	@TableField(typeHandler = JacksonTypeHandler.class)
	@ApiModelProperty("保留字段")
	private Object reserved;

	/*@Override
	public String getTxnCode() {
		return "4004";
	}

	@Override
	public String getUrl() {
		return "/funder/customer/loan/notify";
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
	}*/
}
