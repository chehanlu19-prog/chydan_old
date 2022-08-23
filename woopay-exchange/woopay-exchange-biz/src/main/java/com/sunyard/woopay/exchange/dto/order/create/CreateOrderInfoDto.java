package com.sunyard.woopay.exchange.dto.order.create;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.annotation.Pattern;
import com.sunyard.woopay.common.core.annotation.RangeLength;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zyf
 * @program: woopay
 * @description: 支付订单预创建-订单信息
 * @date 2021-11-22 11:09:01
 */
@Data
public class CreateOrderInfoDto implements ApiReqContentDto {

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
	private String subject;

	/**
	 * 商户编号
	 */
	private String merchantId;


	/**
	 * 订单总金额
	 */
	private String sumAmt;

	/**
	 * 禁用分期标识
	 */
	private String disableStg;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
