package com.sunyard.woopay.service.account.dto.provide.open.balanceAccts;

import com.sunyard.woopay.service.account.dto.provide.BaseReqDto;
import lombok.Data;

@Data
public class BalanceAcctsQueryUserProvideReqDto extends BaseReqDto {
	/**
	 *个人用户 ID
	 */
	private String cusId;
	/**
	 *二级商户 ID
	 */
	private String mchId;
}
