package com.sunyard.woopay.api.enums;

import com.sunyard.woopay.api.util.MapUtil;

import java.util.HashMap;
import java.util.Map;

/**
 * 支付订单查询类型
 */
public enum QueryTypeEnum implements EnumAware {

	QUERY_ALL("0", "查询所有"),
	WAIT_PAYMENT("1", "待支付"),
	WAIT_REIMBURSEMENT("3", "待还款"),
	COMPLETED("6", "已完成"),
	OVERDUE("7", "已逾期");

    private String code;
    private String msg;

    private static Map<String, QueryTypeEnum> map;

    QueryTypeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, QueryTypeEnum acctTypeEnum) {
        if (MapUtil.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, acctTypeEnum);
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
}
