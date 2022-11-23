package com.sunyard.woopay.exchange.dto.refund;

import com.sunyard.woopay.common.core.annotation.MatchPatternList;
import com.sunyard.woopay.common.core.annotation.Pattern;
import com.sunyard.woopay.common.core.annotation.RangeLength;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Description:退款订单查询（新商家）
 * User: li.xiang
 * Date:2022/10/27 10:29
 */
@Data
@ApiModel(value = "退款订单查询（新商家）")
public class QueryRefundOrderMchReqDto implements ApiReqContentDto {

	/**
	 * 外部退款订单号
	 */
	@Pattern(regexp = Regulars.regEx2)
	@RangeLength(min = 12, max = 64)
	@ApiModelProperty(value = "外部退款订单号")
	private String outRefundOrderId;
	/**
	 * 平台退款订单号
	 */
	@MatchPatternList(regexp = {"", Regulars.regEx2}, matchAll = false)
	@ApiModelProperty(value = "平台退款订单号")
	private String refundOrderId;

	@Override
	public void validateParam() {
		if(StringUtils.isEmpty(outRefundOrderId) && StringUtils.isEmpty(refundOrderId)){
			throw new ParamValidateMissException(ParamValidateError.OUT_ORDER_ID_AND_ORDER_ID_ERROR);
		}
	}

}
