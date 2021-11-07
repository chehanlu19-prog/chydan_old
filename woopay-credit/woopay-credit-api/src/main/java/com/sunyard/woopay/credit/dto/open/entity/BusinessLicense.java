package com.sunyard.woopay.credit.dto.open.entity;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.credit.exception.IntoException;
import lombok.Data;
/**
 *
 * @author hongfu
 * @date 2021-03-18 20:21:53
 */
@Data
public class BusinessLicense implements ApiReqContentDto {
	private String copy;
	private String number;
	private String companyName;
	private String companyAddress;
	private String validTime;

	@Override
	public void validateParam() {
		IntoException.isEmpty("营业执照信息中的","营业执照扫描件",copy);
		IntoException.isEmpty("营业执照信息中的","注册号",number);
		IntoException.isEmpty("营业执照信息中的","公司名称",companyName);
		IntoException.isEmpty("营业执照信息中的","注册地址",companyAddress);
		IntoException.isEmpty("营业执照信息中的","营业期限",validTime);
	}
}
