package com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.res;

import com.google.gson.annotations.SerializedName;
import com.sunyard.woopay.service.account.enums.AcctTypeEnum;
import lombok.Data;

import java.util.Map;

/**
 * @author hongfu
 * @version 1.0
 * @date 2021/4/29 10:54
 */
@Data
public class BalanceAcctRespDto {
	/**
	 *电子账簿 ID
	 */
	private String balanceAcctId;
	/**
	 *电子账簿账簿号
	 */
	private String relAcctNo;
	/**
	 *可提现余额
	 */
	private Long settledAmount;
	/**
	 *在途余额
	 */
	private Long pendingAmount;
	/**
	 *不可用余额
	 */
	private Long expensingAmount;
	/**
	 *电子账簿类型
	 */
	private AcctTypeEnum acctType;
	/**
	 *
	 */
	private String remark;
	/**
	 *电子账簿是否被冻结
	 */
	@SerializedName("is_frozen")
	private Boolean frozen;
	/**
	 *备注
	 */
	private Map<String, Object> metadata;
}
