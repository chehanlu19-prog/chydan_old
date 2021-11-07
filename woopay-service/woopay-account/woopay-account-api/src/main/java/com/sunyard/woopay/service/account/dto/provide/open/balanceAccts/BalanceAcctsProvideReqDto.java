package com.sunyard.woopay.service.account.dto.provide.open.balanceAccts;

import com.sunyard.woopay.service.account.dto.provide.BaseReqDto;
import lombok.Data;

@Data
public class BalanceAcctsProvideReqDto extends BaseReqDto {
	/**
	 *平台订单号
	 */
	private String outRequestNo;
	/**
	 *个人用户 ID
	 */
	private String cusId;
	/**
	 *二级商户 ID
	 */
	private String mchId;
	/**
	 *交易授权码
	 */
	private String password;
}
