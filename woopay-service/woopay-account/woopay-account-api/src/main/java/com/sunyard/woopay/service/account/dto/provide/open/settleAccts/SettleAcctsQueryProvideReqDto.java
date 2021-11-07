package com.sunyard.woopay.service.account.dto.provide.open.settleAccts;

import lombok.Data;

@Data
public class SettleAcctsQueryProvideReqDto {
	/**
	 *绑定账户编号
	 */
	private String settleAcctId;
	/**
	 *out_request_no
	 */
	private String outRequestNo;
}
