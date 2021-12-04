package com.sunyard.woopay.service.calc.dto;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ParamValidateError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author jiy.fang
 * @description
 * @date 2021/12/4 16:34
 */
@ApiModel(value = "计费请求")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class CalcuFeeReqDto implements BaseReqContentDto {

	@ApiModelProperty(value = "所属源类型")
	private String blingSrcType;

	@ApiModelProperty(value = "所属源编号")
	private String blingSrcId;

	@ApiModelProperty(value = "计费类型")
	private String type;

	@ApiModelProperty(value = "订单应付金额")
	private String orderPayAmt;

	@ApiModelProperty(value = "拓展字段")
	private String extentionFied;

	@Override
	public void validateParam() {
		if (StringUtils.isEmpty(orderPayAmt)) {
			throw new ParamValidateMissException(ParamValidateError.AMT_ILL_ERROR);
		}
	}
}
