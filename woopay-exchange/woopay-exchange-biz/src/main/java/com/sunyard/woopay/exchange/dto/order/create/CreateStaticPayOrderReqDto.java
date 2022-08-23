package com.sunyard.woopay.exchange.dto.order.create;

import com.sunyard.woopay.common.core.annotation.*;
import com.sunyard.woopay.common.core.constant.regEx.RegularUtil;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.dto.*;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


/**
 *
 */
@Data
@ApiModel(value = "支付订单预创建请求业务参数")
public class CreateStaticPayOrderReqDto implements ApiReqContentDto {

	/**
	 * 外部订单号
	 */
	private String outOrderId;


	/**
	 * 客户编号
	 */
	@MaxLength(64)
	@ApiModelProperty(value = "客户编号")
	private String customerId;

	/**
	 * 订单信息
	 */
	@NotNull
	@Validated
	@ApiModelProperty(value = "订单信息")
	private CreateOrderInfoDto orderInfo;

	/**
	 * 商品信息
	 */
	@NotNull
	@Validated
	@ApiModelProperty(value = "商品信息")
	private List<GoodInfo> goodInfoList;

	/**
	 * 商品数量
	 */
	@Validated
	@MaxLength(64)
	@ApiModelProperty(value = "商品数量")
	private String quantity;

	/**
	 * 商户备用字段
	 */
	@Validated
	@ApiModelProperty(value = "商户备用字段")
	private MerchantRemarkDto merchantRemark;

	/**
	 * 场景信息
	 */
	@ApiModelProperty(value = "场景信息")
	@Validated
	private ScenesInfoDto scenesInfo;

	@ApiModelProperty(value = "业务扩展信息")
	private ExtendParamInfo extendParams;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}

}
