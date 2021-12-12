package com.sunyard.woopay.common.core.constant.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum DeletedFlagEnum {

	DEFAULT("0", "未删除"),
	DELETED("1", "已删除");

	private String code;

	private String name;
	}
