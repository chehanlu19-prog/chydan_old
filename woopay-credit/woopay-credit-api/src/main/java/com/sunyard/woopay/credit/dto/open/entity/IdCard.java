package com.sunyard.woopay.credit.dto.open.entity;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.ValidatorUtil;
import com.sunyard.woopay.credit.exception.IntoException;
import lombok.Data;
/**
 *
 * @author hongfu
 * @date 2021-03-18 20:21:53
 */
@Data
public class IdCard implements ApiReqContentDto {
	private String copy;
	private String national;
	private String name;
	private String number;
	private String validTime;

	@Override
	public void validateParam() {
		if(StringUtils.isEmpty(copy)){
			throw IntoException.COPY_NO_DATA;
		}
		if(StringUtils.isEmpty(national)){
			throw IntoException.NATIONAL_NO_DATA;
		}
		if(StringUtils.isEmpty(name)){
			throw IntoException.NAME_NO_DATA;
		}
		if(StringUtils.isEmpty(number)){
			throw IntoException.NUMBER_NO_DATA;
		}
		if(StringUtils.isEmpty(validTime)){
			throw IntoException.VALID_TIME_NO_DATA;
		}

		if(!ValidatorUtil.isIDCard(number)){
			IntoException.noLegal("IdCard","number",number);
		}
	}
}
