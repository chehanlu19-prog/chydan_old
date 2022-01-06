package com.sunyard.woopay.credit.dto.req;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.credit.dto.resp.ResultRespDto;
import com.sunyard.woopay.credit.exception.IntoException;
import com.sunyard.woopay.credit.sendFunder.FunderRequestContent;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @description:
 * @author: ali.lv
 * @create: 2021/12/10 11:01 上午
 **/
@Data
public class CustRefundNotify implements FunderRequestContent<ResultRespDto> {

	@ApiModelProperty("订单号")
	private String orderId;

	@ApiModelProperty("客户id")
	private String customerId;

	@ApiModelProperty("退款金额")
	private String refundAmt;

	@ApiModelProperty("已还款计划列表")
	private List<RepayPlanListDto> repayPlanList;

	@TableField(typeHandler = JacksonTypeHandler.class)
	@ApiModelProperty("保留字段")
	private Object reserved;

	@Data
	public static class RepayPlanListDto{
		@ApiModelProperty("已还款计划编号")
		private String repayPlanId;
		@ApiModelProperty("支付交易流水")
		private String galleryOrderId;
	}

	@Override
	public String getTxnCode() {
		return "4008";
	}

	@Override
	public String getUrl() {
		return "/funder/customer/refund/notify";
	}

	@Override
	public Class<ResultRespDto> getResponseClass() {
		return null;
	}

	@Override
	public void validateParam() {
		IntoException.isEmpty("客户id",customerId);
		IntoException.isEmpty("订单号",orderId);
		IntoException.isEmpty("退款金额",refundAmt);
	}

}
