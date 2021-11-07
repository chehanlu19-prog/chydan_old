package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 通知类型枚举
 * @date 2021-07-06 09:33:04
 * @Version 1.0
 */
public enum NotifyTypeEnum implements EnumAware{

	PAY_RESULT("payResultNotifyUrl", "支付结果通知地址"),
	REF_RESULT("refResultNotifyUrl", "退款结果通知地址"),
	APPLY_RESULT("applyResultNotifyUrl", "进件结果通知地址"),
	ACCT_VERIFY("acctVerifyNotifyUrl", "账户验证通知地址"),
	WRITE_ACCT("writeAcctNotifyUrl", "支付记账通知地址"),
	DOWN_ACCT("downAcctNotifyUrl", "退款下账通知地址"),
	QUIT_URL("quitUrl", "下单中断跳转地址"),
	RETURN_URL("returnUrl", "支付完毕返回地址"),
	;

	private String code;
	private String msg;

	private static Map<String, NotifyTypeEnum> map;

	NotifyTypeEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, NotifyTypeEnum notifyTypeEnum) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, notifyTypeEnum);
	}

	public static NotifyTypeEnum get(String code) {
		return map.get(code);
	}

	@Override
	public String getCode() {
		return code;
	}

	@Override
	public String getMsg() {
		return msg;
	}
}
