package com.sunyard.woopay.service.account.dto.provide.open.balanceAccts;

import com.sunyard.woopay.service.account.dto.provide.BaseReqDto;
import lombok.Data;

@Data
public class BalanceAcctsQuerySysProvideReqDto extends BaseReqDto {
	/**
	 * 电子账簿 ID
	 */
	private String balanceAcctId;
}
