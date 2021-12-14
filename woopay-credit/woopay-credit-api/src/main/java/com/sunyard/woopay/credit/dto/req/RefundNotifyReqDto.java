package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description:退款通知
 * @author: ali.lv
 * @create: 2021/12/9 7:14 下午
 **/
@Data
public class RefundNotifyReqDto implements ApiReqContentDto {

	@ApiModelProperty("订单号")
	private String orderId;

	@ApiModelProperty("支付交易流水")
	private String galleryOrderId;

	@ApiModelProperty("退款订单编号")
	private String refundOrderId;

	@ApiModelProperty("退款金额")
	private String refundAmt;

	@ApiModelProperty("退款时间")
	private String refundTime;

	@Override
	public void validateParam() {
		IntoException.isEmpty("订单号",orderId);
		IntoException.isEmpty("支付交易流水",galleryOrderId);
		IntoException.isEmpty("退款金额",refundAmt);
		IntoException.isEmpty("退款时间",refundTime);
	}
}
