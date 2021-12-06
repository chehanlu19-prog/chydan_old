package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description: 向资方推送放款结果
 * @author: ali.lv
 * @create: 2021/11/25 5:42 下午
 **/
@Data
public class NoticeLoanResultToFunderReqDto implements ApiReqContentDto {
	@ApiModelProperty(value="借据号")
	private String orderId;

	@ApiModelProperty(value="支付订单号")
	private String payOrderId;

	@ApiModelProperty(value="客户编号")
	private String customerId;

	@ApiModelProperty(value="商户编号")
	private String merchantId;

	@ApiModelProperty(value="资方编号")
	private String funderId;

	@ApiModelProperty(value="放款金额")
	private String loanAmt;

	@ApiModelProperty(value="放款结果")
	private String loanResult;

	@Override
	public void validateParam() {

	}
}
