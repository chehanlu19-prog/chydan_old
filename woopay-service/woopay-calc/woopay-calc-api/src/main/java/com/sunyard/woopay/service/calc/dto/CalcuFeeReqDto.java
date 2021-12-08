package com.sunyard.woopay.service.calc.dto;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateIllegalException;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ParamValidateError;
import com.sunyard.woopay.service.calc.enums.CalcFeeError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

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

	@ApiModelProperty(value = "所属源类型",required = true)
	private String blingSrcType;

	@ApiModelProperty(value = "所属源编号",required = true)
	private String blingSrcId;

	@ApiModelProperty(value = "计费类型",required = true)
	private String type;

	@ApiModelProperty(value = "订单金额",required = true)
	private BigDecimal orderPayAmt;

	@ApiModelProperty(value = "所属通道编号",required = true)
	private String blngGalleryNo;

	@ApiModelProperty(value = "计费类目")
	private String category;

	@ApiModelProperty(value = "拓展字段")
	private String extentionFied;

	@Override
	public void validateParam() {
		if (StringUtils.isEmpty(blingSrcType)) {
			throw new ParamValidateIllegalException(CalcFeeError.MISSING_BLNG_SRC_TYPE);
		}
		if (StringUtils.isEmpty(blingSrcId)) {
			throw new ParamValidateIllegalException(CalcFeeError.MISSING_BLNG_SRC_ID);
		}
		if (StringUtils.isEmpty(type)) {
			throw new ParamValidateIllegalException(CalcFeeError.MISSING_TYPE);
		}
		if (StringUtils.isEmpty(blngGalleryNo)) {
			throw new ParamValidateIllegalException(CalcFeeError.MISSING_BLNG_GALLERY_NO);
		}
		if (StringUtils.isEmpty(String.valueOf(orderPayAmt)) || "null".equals(String.valueOf(orderPayAmt))) {
			throw new ParamValidateIllegalException(CalcFeeError.MISSING_ORDER_PAY_AMT);
		}
	}
}
