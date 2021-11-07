package com.sunyard.woopay.credit.dto.open.entity;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ValidatorUtil;
import com.sunyard.woopay.credit.exception.IntoException;
import lombok.Data;
/**
 *
 * @author hongfu
 * @date 2021-03-18 20:21:53
 */
@Data
public class LegalPersonIdCard implements ApiReqContentDto {
	private String name;
	private String type;
	private String copy;
	private String national;
	private String number;
	private String validTime;

	@Override
	public void validateParam() {
		IntoException.isEmpty("LegalPersonIdCard","name",name);
		IntoException.isEmpty("LegalPersonIdCard","type",type);
		IntoException.isEmpty("LegalPersonIdCard","copy",copy);
		IntoException.isEmpty("LegalPersonIdCard","national",national);
		IntoException.isEmpty("LegalPersonIdCard","number",number);
		IntoException.isEmpty("LegalPersonIdCard","validTime",validTime);

		if(!ValidatorUtil.isIDCard(number)){
			IntoException.noLegal("LegalPersonIdCard","number",number);
		}
	}
}
