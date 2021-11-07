package com.sunyard.woopay.credit.dto.open;

import lombok.Data;
/**
 *
 * @author hongfu
 * @date 2021-03-18 20:21:53
 */
@Data
public class SettleAcctsReq {
	private String outRequestNo;
	private String cusId;
	private String mchId;
	private String bankAcctType;
	private String bankCode;
	private String bankAddressCode;
	private String bankBranchCode;
	private String bankAcctNo;
}
