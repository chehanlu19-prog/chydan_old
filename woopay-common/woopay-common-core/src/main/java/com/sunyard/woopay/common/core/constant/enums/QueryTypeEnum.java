package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 还款状态枚举
 */
public enum QueryTypeEnum implements EnumAware {

    QUERY_ALL("0", "查询所有"),
	WAIT_PAY("1", "待支付"),
	WAIT_REPAY("4", "待还款"),
	REPAY_SUCCESS("7", "已完成"),
    OVERDUE("8", "已逾期");

    private String code;
    private String msg;

    private static Map<String, QueryTypeEnum> map;

    QueryTypeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, QueryTypeEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static QueryTypeEnum get(String code) {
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

    public static Map<String, QueryTypeEnum> getList() {
        return map;
    }
}
