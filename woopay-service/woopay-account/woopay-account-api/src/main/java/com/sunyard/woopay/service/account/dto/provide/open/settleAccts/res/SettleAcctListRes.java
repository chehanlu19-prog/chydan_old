package com.sunyard.woopay.service.account.dto.provide.open.settleAccts.res;

import lombok.Data;

import java.util.List;

/**
 * @author hongfu
 * @version 1.0
 * @date 2021/4/29 16:11
 */
@Data
public class SettleAcctListRes {
	private List<SettleAcctRes> settleAccts;
}
