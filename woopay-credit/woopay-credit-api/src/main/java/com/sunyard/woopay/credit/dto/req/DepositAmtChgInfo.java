package com.sunyard.woopay.credit.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author taoye
 * @version 1.0
 * @desc 保证金变动信息
 * @date 2022/5/5 10:58
 */
@Data
public class DepositAmtChgInfo {

	/**
	 * 可用余额变动金额
	 */
	@ApiModelProperty(value = "可用余额变动金额")
	private String changeUsableAmt;

	/**
	 * 冻结金额变的金额
	 */
	@ApiModelProperty(value = "冻结金额变的金额")
	private String changeFrozenAmt;

	/**
	 * 当前保证金的比例
	 */
	@ApiModelProperty(value = "当前保证金的比例")
	private String depositRatio;
}
