package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

import java.lang.reflect.Array;

@Data
public class CombinedDepositsRes {
	private String combinedDepositId;
	private String combinedOutOrderNo;
	private Array depositResults;


}
