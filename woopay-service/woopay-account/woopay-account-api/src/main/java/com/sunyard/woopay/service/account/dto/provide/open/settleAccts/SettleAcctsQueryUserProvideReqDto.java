package com.sunyard.woopay.service.account.dto.provide.open.settleAccts;

import lombok.Data;

@Data
public class SettleAcctsQueryUserProvideReqDto {
	/**
	 * 个人用户 ID
	 */
	private String cusId;
	/**
	 * 二级商户 ID
	 */
	private String mchId;

}
