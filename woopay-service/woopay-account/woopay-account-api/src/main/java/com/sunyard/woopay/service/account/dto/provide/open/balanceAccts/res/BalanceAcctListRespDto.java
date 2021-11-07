package com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.res;

import lombok.Data;

import java.util.List;

/**
 * @author hongfu
 * @version 1.0
 * @date 2021/4/29 10:54
 */
@Data
public class BalanceAcctListRespDto {
	/**
	 * 电子账簿信息列表
	 */
	private List<BalanceAcctRespDto> balanceAcctRespDtos;
}
