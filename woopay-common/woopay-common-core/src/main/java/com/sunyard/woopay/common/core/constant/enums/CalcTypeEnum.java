package com.sunyard.woopay.common.core.constant.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CalcTypeEnum {

	PLAT_FEE("00", "平台服务费"),
	REFUND_FEE("01", "退款备付金"),
	GALLERY_FEE("02", "通道手续费"),
	WITHDRAWAL_FEE("03", "提现手续费");

	private String code;

	private String name;
	}
