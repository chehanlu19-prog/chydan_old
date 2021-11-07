package com.sunyard.woopay.credit.dto.open.entity;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import lombok.Data;
/**
 *
 * @author hongfu
 * @date 2021-03-18 20:21:53
 */
@Data
public class TaxRegistrationCert implements ApiReqContentDto {
	private String copy;
	private String number;

	@Override
	public void validateParam() {

	}
}
