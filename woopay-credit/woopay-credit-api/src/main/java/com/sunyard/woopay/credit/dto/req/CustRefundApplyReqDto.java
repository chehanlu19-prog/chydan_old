package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description:客户退款申请
 * @author: ali.lv
 * @create: 2021/12/10 10:42 上午
 **/
@Data
public class CustRefundApplyReqDto implements ApiReqContentDto {

	@ApiModelProperty("订单号")
	private String orderId;

	@ApiModelProperty("退款金额")
	private String refundAmt;

	@Override
	public void validateParam() {
		IntoException.isEmpty("订单号",orderId);
		IntoException.isEmpty("退款金额",refundAmt);
	}
}
