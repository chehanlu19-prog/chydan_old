package com.sunyard.woopay.credit.dto.req;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @description:
 * @author: ali.lv
 * @create: 2021/12/10 11:01 上午
 **/
@Data
public class CustRefundNotify implements ApiReqContentDto {

	@ApiModelProperty("订单号")
	private String orderId;

	@ApiModelProperty("客户id")
	private String customerId;

	@ApiModelProperty("退款金额")
	private String refundAmt;

	@ApiModelProperty("已还款计划列表")
	private List<CustRefundNotify.RepayPlanListDto> repayPlanList;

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
	public void validateParam() {
		IntoException.isEmpty("客户id",customerId);
		IntoException.isEmpty("订单号",orderId);
		IntoException.isEmpty("退款金额",refundAmt);
	}

}
