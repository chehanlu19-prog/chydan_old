package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description:放款通知
 * @author: ali.lv
 * @create: 2021/12/12 11:14 上午
 **/
@Data
public class CustLoanNotifyReqDto implements ApiReqContentDto {

	@ApiModelProperty("订单号")
	private String orderId;

	@ApiModelProperty("支付交易流水")
	private String galleryOrderId;

	@ApiModelProperty("商户号")
	private String merchantId;

	@ApiModelProperty("客户号")
	private String customerId;

	@ApiModelProperty("放款金额")
	private String loanAmt;

	@Override
	public void validateParam() {
		IntoException.isEmpty("订单号",orderId);
		IntoException.isEmpty("支付交易流水",galleryOrderId);
		IntoException.isEmpty("放款金额",loanAmt);
		IntoException.isEmpty("商户号",merchantId);
		IntoException.isEmpty("客户号",customerId);
	}
}
