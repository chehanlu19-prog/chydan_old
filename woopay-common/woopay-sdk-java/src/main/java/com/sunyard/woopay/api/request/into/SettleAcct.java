package com.sunyard.woopay.api.request.into;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SettleAcct {
	private String type;
	private String bankCode;
	private String name;
	private String bankAddressCode;
	private String bankBranchCode;
	private String bankAcctNo;
}
