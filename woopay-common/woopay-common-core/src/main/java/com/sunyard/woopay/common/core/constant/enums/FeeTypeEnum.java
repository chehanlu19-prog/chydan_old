package com.sunyard.woopay.common.core.constant.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author woopay
 * @date 2019-05-16
 * <p>
 * 手续费类型
 */
@Getter
@AllArgsConstructor
public enum FeeTypeEnum {

	TRANSACTION("A", "交易手续费"),

	WITHDRAWAL("B", "提现手续费");

	/**
	 * 类型
	 */
	private String type;

	/**
	 * 描述
	 */
	private String description;

}
