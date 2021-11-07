package com.sunyard.woopay.service.account.dto.provide;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AcctValidationParam {
	private String type;
	private String acctName;
	private String acctNo;
	private BigDecimal payAmount;
	private String destAcctNo;
	private String destAcctName;
	private String destAcctBankBranchCode;
	private String destAcctBankAddressCode;
	private String memo;
	private LocalDateTime deadline;
}
