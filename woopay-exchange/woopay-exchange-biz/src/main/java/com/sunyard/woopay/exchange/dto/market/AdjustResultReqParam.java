package com.sunyard.woopay.exchange.dto.market;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @version 1.0
 * @Description
 * @Author lvzhen
 * @Date 2023/02/21 17:44:36
 */
@Data
public class AdjustResultReqParam implements ApiReqContentDto {
	/**
	 * 调整流水编号
	 */
	@NotNull
	@ApiModelProperty(value = "调整流水编号")
	private String discountMktId;

	/**
	 * 状态
	 */
	@NotNull
	@ApiModelProperty(value = "状态")
	private String status;


	private String discountAmt;
	/**
	 * 实际调整金额
	 */
	@NotNull
	@ApiModelProperty(value = "实际调整金额")
	private String actualDiscountAmt;

	/**
	 * 类型
	 */
	@ApiModelProperty(value = "营销类型 coupon-优惠券 vouche-折扣立减")
	private String discountType;

	private String result;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
