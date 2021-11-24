package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/11/22
 */
@Data
@ApiModel
public class QuotaChangeReqDto implements ApiReqContentDto {

	@ApiModelProperty("商户编号")
	private String merchantId;

	@ApiModelProperty("客户编号")
	private String customerId;

	@ApiModelProperty("支付订单编号")
	private String payOrderId;

	@ApiModelProperty("还款订单编号")
	private String repayOrderId;

	@ApiModelProperty("退款订单编号")
	private String refundOrderId;

	@ApiModelProperty("变更类型")
	private String changeType;

	@ApiModelProperty("变更金额")
	private String changeAmout;

	@Override
	public void validateParam() {

	}
}
