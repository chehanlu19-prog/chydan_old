package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

import java.lang.reflect.Array;

@Data
public class AllocationsRes {
	private String allocationId;
	private String outOrderNo;
	private String payBalanceAcctId;
	private String status;
	private String createdAt;
	private Array transferResults;
//	private String outOrderNo;
//private String payBalanceAcctId;
//	private String recvBalanceAcctId;
//	private String amount;
//	private String status;
//	private String reason;
//	private String createdAt;


}
