package com.sunyard.woopay.exchange.dto.order.create;

import com.sunyard.woopay.common.core.annotation.*;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.exchange.dto.GoodInfo;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;


/**
 * @version 1.0
 * @Description 商城下单请求
 * @Author lvzhen
 * @Date 2022/09/08 17:36:29
 */
@Data
@ApiModel(value = "商城下单请求")
public class CreateMallPayOrderReqDto implements ApiReqContentDto {


	/**
	 * 外部订单号
	 */
	@NotNull
	@Pattern(regexp = Regulars.regEx2)
	@RangeLength(min = 12, max = 64)
	@ApiModelProperty(value = "外部订单号")
	private String outOrderId;

	/**
	 * 订单标题
	 */
	@NotNull
	@MaxLength(255)
	@ApiModelProperty(value = "订单标题")
	private String subject;


	/**
	 * 订单总金额
	 */
	@NotNull
	@MaxLength(32)
	@Amount
	@ApiModelProperty(value = "订单总金额")
	private String orderAmt;

	/**
	 * 支付超时时间
	 */
	@IsInteger(min = 5, max = 120)
	@ApiModelProperty(value = "支付超时时间")
	private String overTime;


	/**
	 * 用户信息
	 */
	@NotNull
	@Validated
	@ApiModelProperty(value = "用户信息")
	private CreateMallCustomerReqDto customerInfo;

	/**
	 * 商户信息
	 */
	@NotNull
	@Validated
	@ApiModelProperty(value = "商户信息")
	private CreateUnionMerchantReqDto merchantInfo;


	/**
	 * 商品信息
	 */
	@NotNull
	@Validated
	@ApiModelProperty(value = "商品信息")
	private List<GoodInfo> goodInfoList;


	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
		if (this.orderAmt == null || new BigDecimal(this.orderAmt).compareTo(new BigDecimal("0.01")) < 0) {
			throw new ParamValidateMissException(ParamValidateError.AMT_ILL_ERROR);
		}
	}

}
