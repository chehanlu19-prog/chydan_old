package com.sunyard.woopay.credit.dto.open.entity;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.credit.exception.IntoException;
import lombok.Data;
/**
 *
 * @author hongfu
 * @date 2021-03-18 20:21:53
 */
@Data
public class SettleAcct implements ApiReqContentDto {
	private String type;
	private String bankCode;
	private String name;
	private String bankAddressCode;
	private String bankBranchCode;
	private String bankAcctNo;

	@Override
	public void validateParam() {
//		if(StringUtils.isEmpty(type)){
//			throw IntoException.SETTLE_ACCT_TYPE_NO_DATA;
//		}
		if(StringUtils.isEmpty(bankCode)){
			throw IntoException.SETTLE_ACCT_BANK_CODE_NO_DATA;
		}
		if(StringUtils.isEmpty(name)){
			throw IntoException.SETTLE_ACCT_NAME_NO_DATA;
		}
		if(StringUtils.isEmpty(bankAddressCode)){
			throw IntoException.SETTLE_ACCT_BANK_ADDRESS_CODE_NO_DATA;
		}
		if(StringUtils.isEmpty(bankBranchCode)){
			throw IntoException.SETTLE_ACCT_BANK_BRANCH_CODE_NO_DATA;
		}
		if(StringUtils.isEmpty(bankAcctNo)){
			throw IntoException.SETTLE_ACCT_BANK_ACCT_NO_NO_DATA;
		}
	}
}
