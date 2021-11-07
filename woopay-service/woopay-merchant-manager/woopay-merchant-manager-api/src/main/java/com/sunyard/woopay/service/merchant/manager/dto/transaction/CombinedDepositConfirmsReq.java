package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

import java.lang.reflect.Array;

@Data
public class CombinedDepositConfirmsReq {
	private String outOrderNo;
	private String guaranteeDepositId;
	private String amount;
	private Array transferParams;

}
