package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import lombok.Data;

/**
 * @author taoye
 * @description 根据商户查询门店列表
 * @date 2022-09-29 15:28
 */
@Data
public class QueryStoreByMerchantReq implements ApiReqContentDto {

	/**
	 * 商户id
	 */
	@NotNull
	private String merchantId;

	@Override
	public void validateParam() {
		//必输性校验
		ParamValidateUtils.validate(this);
	}
}
