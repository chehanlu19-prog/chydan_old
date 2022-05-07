package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author taoye
 * @version 1.0
 * @desc 保证金信息
 * @date 2022/5/5 10:55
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
