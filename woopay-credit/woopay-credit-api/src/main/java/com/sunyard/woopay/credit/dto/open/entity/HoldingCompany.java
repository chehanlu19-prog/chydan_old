package com.sunyard.woopay.credit.dto.open.entity;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import lombok.Data;
/**
 *
 * @author hongfu
 * @date 2021-03-18 20:21:53
 */
@Data
public class HoldingCompany implements ApiReqContentDto {
	/**
	 * 股东类型
	 */
	private String type;

	/**
	 * 实际控制企业名称
	 */
	private String name;

	/**
	 * 实际控制企业营业执照号
	 */
	private String licenseNumber;

	/**
	 * 实际控制企业营业期限
	 */
	private String licenseValidTime;

	@Override
	public void validateParam() {

	}
}
