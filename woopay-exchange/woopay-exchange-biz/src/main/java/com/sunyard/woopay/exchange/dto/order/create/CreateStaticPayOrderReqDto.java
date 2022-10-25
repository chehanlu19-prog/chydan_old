package com.sunyard.woopay.exchange.dto.order.create;

import com.sunyard.woopay.common.core.annotation.Amount;
import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.annotation.Validated;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;


/**
 * @version 1.0
 * @Description
 * @Author lvzhen
 * @Date 2022/09/02 14:37:47
 */
@Data
@ApiModel(value = "支付订单预创建请求业务参数")
public class CreateStaticPayOrderReqDto implements ApiReqContentDto {

	/**
	 * 客户编号
	 */
	@NotNull
	@MaxLength(64)
	@ApiModelProperty(value = "客户编号")
	private String customerId;

	/**
	 * 订单总金额
	 */
	@NotNull
	@MaxLength(32)
	@Amount
	private String orderAmt;

	/**
	 * 商户
	 */
	@Validated
	@ApiModelProperty(value = "商户")
	private CreateStaticMerchantReqDto merchantInfo;

	@NotNull
	private String logoUrl;


	@ApiModelProperty(value = "业务扩展信息")
	private ExtendParamInfo extendParams;

	@MaxLength(32)
	@Amount
	@ApiModelProperty(value = "商家优惠金额")
	private String mchMktAmt;

	@MaxLength(32)
	@Amount
	@ApiModelProperty(value = "商家订单金额")
	private String mchOrderAmt;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
		if (this.orderAmt == null || new BigDecimal(this.orderAmt).compareTo(new BigDecimal("0.04")) < 0) {
			throw new ParamValidateMissException(ParamValidateError.AMT_ILL_ERROR);
		}
	}

}
