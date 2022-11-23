package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.NotNull;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author taoye
 * @description 保证金信息
 * @date 2022-09-27 14:52
 */
@Data
public class DepositAmtInfo {
	/**
	 * 可用余额
	 */
	@NotNull
	@ApiModelProperty(value = "可用余额")
	private String usableAmt;

	/**
	 * 冻结金额
	 */
	@NotNull
	@ApiModelProperty(value = "冻结金额")
	private String frozenAmt;
}
