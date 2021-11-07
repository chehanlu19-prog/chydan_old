package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

import java.lang.reflect.Array;

@Data
public class BalanceTransactionsRes {
	private String total;
	private Array data;

}
