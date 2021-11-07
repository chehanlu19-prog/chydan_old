package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

import java.lang.reflect.Array;

@Data
public class CombinedDepositsQueryRes {
	private String combinedDepositId;
	private String combinedOutOrderNo;
	private Array depositResults;


}
