package com.sunyard.woopay.exchange.dto.order.create;

import com.sunyard.woopay.common.core.annotation.*;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zyf
 * @program: woopay
 * @description: 支付订单预创建-订单信息
 * @date 2021-11-22 11:09:01
 */
@Data
public class CreateOrderInfoDto implements ApiReqContentDto {


	/**
	 * 订单标题
	 */
	@NotNull
	@MaxLength(255)
	@NotContainSpecialChar(isCpcn = true)
	@ApiModelProperty(value = "订单标题")
	private String subject;

	/**
	 * 商户编号
	 */
	@NotNull
	@MaxLength(32)
	private String merchantId;


	/**
	 * 订单总金额
	 */
	@NotNull
	@MaxLength(32)
	@Amount
	private String sumAmt;

	/**
	 * 禁用分期标识
	 */
	@NotNull
	@RangeValues({"0", "1"})
	@ApiModelProperty(value = "禁用分期标识")
	private String disableStg;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
		if (this.sumAmt == null || new BigDecimal(this.sumAmt).compareTo(new BigDecimal("0.04")) < 0) {
			throw new ParamValidateMissException(ParamValidateError.AMT_ILL_ERROR);
		}
	}
}
