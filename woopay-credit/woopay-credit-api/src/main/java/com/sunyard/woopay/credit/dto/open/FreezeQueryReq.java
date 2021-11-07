package com.sunyard.woopay.credit.dto.open;

import lombok.Data;
/**
 *
 * @author hongfu
 * @date 2021-03-18 20:21:53
 */
@Data
public class FreezeQueryReq {
	private String balanceAcctFreezeId;
	private String outRequestNo;
}
