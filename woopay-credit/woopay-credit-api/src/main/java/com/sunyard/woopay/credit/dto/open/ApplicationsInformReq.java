package com.sunyard.woopay.credit.dto.open;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.StringUtils;
import lombok.Data;
/**
 *
 * @author hongfu
 * @date 2021-03-18 20:21:53
 */
@Data
public class ApplicationsInformReq implements ApiReqContentDto {
	private String applicationType;

	@Override
	public void validateParam() {
		if(StringUtils.isEmpty(applicationType)){
//			throw ParamValidateException.ORDER_NO_REQ_GUARANT_ORD_ID_ERROR;
		}

	}
}
