package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 还款状态枚举
 */
public enum CreditRepayStatusEnum implements EnumAware {

    NO_REPAY("0", "未还款"),
	WAIT_REPAY("1", "还款中"),
	REPAY_SUCCESS("2", "已还款"),
	WAIT_REFUND("3", "退款中"),
    REFUND_SUCCESS("4", "已退款"),
	OVERDUE("5", "已逾期"),
	NOTIFY_SUCCESS("6", "还款通知资方成功"),
	NOTIFY_FAIL("7", "还款通知资方失败");

    private String code;
    private String msg;

    private static Map<String, CreditRepayStatusEnum> map;

    CreditRepayStatusEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, CreditRepayStatusEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static CreditRepayStatusEnum get(String code) {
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

    public static Map<String, CreditRepayStatusEnum> getList() {
        return map;
    }
}
