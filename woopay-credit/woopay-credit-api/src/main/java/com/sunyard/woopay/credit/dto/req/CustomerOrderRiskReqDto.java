package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description:客户订单风控
 * @Auther: li.xiang
 * @create: 2021/11/22
 */
@Data
@ApiModel
public class CustomerOrderRiskReqDto implements ApiReqContentDto {

	@ApiModelProperty("商户编号")
	private String merchantId;

	@ApiModelProperty("客户编号")
	private String customerId;

	@ApiModelProperty("客户名称")
	private String customerName;

	@ApiModelProperty("支付订单编号")
	private String payOrderId;

	@ApiModelProperty("订单金额")
	private String payOrderAmout;

	@Override
	public void validateParam() {

	}
}
