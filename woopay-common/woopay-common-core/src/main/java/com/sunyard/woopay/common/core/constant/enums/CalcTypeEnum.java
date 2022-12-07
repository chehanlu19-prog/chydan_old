package com.sunyard.woopay.common.core.constant.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CalcTypeEnum {

	PLAT_FEE("01", "平台服务费"),
	REFUND_FEE("02", "退款备付金"),
	GALLERY_FEE("03", "通道手续费"),
	WITHDRAWAL_FEE("04", "提现手续费");

	private String code;

	private String name;
	}
