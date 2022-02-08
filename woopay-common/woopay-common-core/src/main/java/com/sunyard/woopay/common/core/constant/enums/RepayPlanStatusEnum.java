package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 还款计划还款状态枚举
 */
public enum RepayPlanStatusEnum implements EnumAware {

    NOT_REPAY("0", "未还款"),
//	INTO_REPAY("1", "还款中"),
	REPAY_OVER("2", "已还款"),
    REFUNDING("6", "退款中"),
    REFUND("3", "已退款"),
	OVERDUE("4", "已逾期");

    private String code;
    private String msg;

    private static Map<String, RepayPlanStatusEnum> map;

    RepayPlanStatusEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, RepayPlanStatusEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static RepayPlanStatusEnum get(String code) {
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

    public static Map<String, RepayPlanStatusEnum> getList() {
        return map;
    }
}
