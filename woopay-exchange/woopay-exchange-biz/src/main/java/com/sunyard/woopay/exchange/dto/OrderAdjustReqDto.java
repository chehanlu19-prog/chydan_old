package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.annotation.Pattern;
import com.sunyard.woopay.common.core.annotation.RangeLength;
import com.sunyard.woopay.common.core.annotation.Validated;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.exchange.dto.discount.DiscountDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


/**
 * @Description 订单调整
 * @Author : zyf
 * @Date : 2021/11/26 16:33
 * @Version : 1.0
 */
@Data
@ApiModel(value = "订单调整请求业务参数")
public class OrderAdjustReqDto implements ApiReqContentDto {

	/**
	 * 订单编号
	 */
	@NotNull
	@Pattern(regexp = Regulars.regEx2)
	@RangeLength(min = 12, max = 64)
	@ApiModelProperty(value="订单编号")
	private String orderId;

	/**
	 * 调整列表
	 */
	@NotNull
	@Validated
	@ApiModelProperty(value="调整列表")
	private List<DiscountDto> adjustList;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}

}
