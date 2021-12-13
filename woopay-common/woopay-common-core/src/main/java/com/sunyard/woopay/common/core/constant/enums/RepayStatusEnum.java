package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 还款状态枚举
 */
public enum RepayStatusEnum implements EnumAware {

    WAIT_REPAY("1", "待还款"),
	REPAYTING("2", "还款中"),
	REPAY_SUCCESS("3", "已还款"),
	REPAY_FAILD("4", "还款失败"),
    OVERDUE("5", "已逾期"),
    ACCT_SUCCESS("6", "已记账");

    private String code;
    private String msg;

    private static Map<String, RepayStatusEnum> map;

    RepayStatusEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, RepayStatusEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static RepayStatusEnum get(String code) {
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

    public static Map<String, RepayStatusEnum> getList() {
        return map;
    }
}
