package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

import java.lang.reflect.Array;

@Data
public class CombinedGuaranteeDepositsQueryRes {
	private String combinedGuaranteeDepositId;
	private String combinedOutOrderNo;
	private Array guaranteeDepositResults;


}
