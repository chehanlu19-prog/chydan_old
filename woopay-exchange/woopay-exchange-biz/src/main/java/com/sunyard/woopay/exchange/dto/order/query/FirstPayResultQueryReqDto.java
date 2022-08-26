package com.sunyard.woopay.exchange.dto.order.query;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description: 首款支付结果查询
 * @author: ali.lv
 * @create: 2022/8/16 1:56 下午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FirstPayResultQueryReqDto implements ApiReqContentDto {

	@NotNull
	@ApiModelProperty("订单号")
	private String orderId;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
