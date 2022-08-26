package com.sunyard.woopay.exchange.dto.order.create;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.annotation.Validated;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.exchange.dto.GoodInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


/**
 *
 */
@Data
@ApiModel(value = "支付订单预创建请求业务参数")
public class CreateUnionPayOrderReqDto implements ApiReqContentDto {


	/**
	 * 订单信息
	 */
	@NotNull
	@Validated
	@ApiModelProperty(value = "订单信息")
	private CreateUnionOrderInfoDto orderInfo;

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
	private String extendParams;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}

}
