package com.sunyard.woopay.exchange.dto.order.create;

import com.sunyard.woopay.common.core.annotation.*;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author
 * @program:
 * @description: 统一创建订单
 * @date 2021-11-22 11:09:01
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateUnionOrderInfoDto implements ApiReqContentDto {

	/**
	 * 外部订单号
	 */
	@NotNull
	@Pattern(regexp = Regulars.regEx2)
	@RangeLength(min = 12, max = 64)
	@ApiModelProperty(value = "外部订单号")
	private String outOrderId;

	/**
	 * 业务渠道
	 */
	@NotNull
	@RangeValues({"ORDER_CHYDAN_APP", "ORDER_MER_APP", "ORDER_WECHAT_APP", "ORDER_MER_SYSTEM"})
	@NotContainChinese
	@RangeLength(min = 1, max = 32)
	@ApiModelProperty(value = "业务渠道")
	private String bizChannel;


	/**
	 * 支付场景
	 */
	@NotNull
	@RangeValues({"ONLINE", "STATIC_CODE", "DYNAMIC_CODE", "SCAN"})
	@NotContainChinese
	@RangeLength(min = 1, max = 32)
	@ApiModelProperty(value = "支付场景")
	private String bizCode;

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
	private String orderSumAmt;

	/**
	 * 支付超时时间
	 */
	@IsInteger(min = 5, max = 1440)
	@ApiModelProperty(value = "支付超时时间")
	private String overTime;

	/**
	 * 禁用分期标识
	 */
	private String disableStg;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
