package com.sunyard.woopay.credit.dto.open.entity;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import lombok.Data;
/**
 *
 * @author hongfu
 * @date 2021-03-18 20:21:53
 */
@Data
public class BusinessInfo implements ApiReqContentDto {
	private String type;
	private String subType;
	private String economy;
	private String scale;

	@Override
	public void validateParam() {

	}
}
