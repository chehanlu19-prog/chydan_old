package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description: 根据客户待还款订单查询商户信息
 * @author: ali.lv
 * @create: 2022/8/16 1:56 下午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class QueryCustWaitRepayMchInfoReqDto implements ApiReqContentDto {

	@NotNull
	@ApiModelProperty("用户编号")
	private String userId;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
