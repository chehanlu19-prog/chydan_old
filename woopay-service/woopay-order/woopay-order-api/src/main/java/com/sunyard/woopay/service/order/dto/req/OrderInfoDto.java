package com.sunyard.woopay.service.order.dto.req;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description:
 * @Auther: li.xiang
 * @creae: 2021/11/29
 */
@Data
@ApiModel
public class OrderInfoDto implements BaseReqContentDto {

	@ApiModelProperty("订单标题")
	private String subject;

	@ApiModelProperty("商户号")
	private String merchantId;

	@ApiModelProperty("商户名称")
	private String merchantName;

	@ApiModelProperty("订单总金额")
	private BigDecimal orderSumAmt;

	@ApiModelProperty("商户收款账簿号")
	private String inAcctNo;

	@ApiModelProperty("描述")
	private Object description;

	@Override
	public void validateParam() {

	}
}
