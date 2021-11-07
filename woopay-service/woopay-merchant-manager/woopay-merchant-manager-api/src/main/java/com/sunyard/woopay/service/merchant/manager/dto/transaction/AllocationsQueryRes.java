package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

import java.lang.reflect.Array;

@Data
public class AllocationsQueryRes {
	private String allocationId;
	private String outOrderNo;
	private String payBalanceAcctId;
	private String status;
	private String createdAt;
	private Array transferResults;
}
