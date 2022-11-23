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
 * @Description 统一创建订单
 * @Author lvzhen
 * @Date 2022/09/08 17:36:29
 */
@Data
@ApiModel(value = "支付订单预创建请求业务参数")
public class CreateUnionPayOrderReqDto implements ApiReqContentDto {


	/**
	 * 外部订单号
	 */
	@NotNull
	@Pattern(regexp = Regulars.regEx2)
	@RangeLength(min = 12, max = 64)
	@ApiModelProperty(value = "外部订单号")
	private String outOrderId;


	/**
	 * 支订单来源
	 */
	@NotNull
	@RangeValues({"ORDER_CHYDAN_APP", "ORDER_MER_APP", "ORDER_MER_MINI_APP", "ORDER_WECHAT_APP", "ORDER_MER_SYSTEM"})
	@NotContainChinese
	@RangeLength(min = 1, max = 32)
	@ApiModelProperty(value = "订单来源")
	private String orderSource;

	/**
	 * 产品码
	 */
	@NotNull
	@RangeValues({"ONLINE", "STATIC_CODE", "DYNAMIC_CODE", "SCAN"})
	@NotContainChinese
	@RangeLength(min = 1, max = 32)
	@ApiModelProperty(value = "产品码")
	private String productCode;

	/**
	 * 订单标题
	 */
	@NotNull
	@MaxLength(255)
//	@NotContainSpecialChar(isCpcn = true)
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
	 * 禁用分期标识
	 */
	@RangeValues({"CAN_STAGE", "DIS_STAGE"})
	@NotContainChinese
	@RangeLength(min = 1, max = 32)
	@ApiModelProperty(value = "禁用分期标识")
	private String disableStg;


	/**
	 * 用户信息
	 */
	@NotNull
	@Validated
	@ApiModelProperty(value = "用户信息")
	private CreateUnionCustomerReqDto customerInfo;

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

	@ApiModelProperty(value = "业务扩展信息")
	private ExtendParamInfo extendParams;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
		if (this.orderAmt == null || new BigDecimal(this.orderAmt).compareTo(new BigDecimal("0.04")) < 0) {
			throw new ParamValidateMissException(ParamValidateError.AMT_ILL_ERROR);
		}
	}

}
