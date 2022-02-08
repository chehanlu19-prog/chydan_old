package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 退款状态枚举
 */
public enum RefundStatusEnum implements EnumAware {

    WAIT_REFUND("1", "已受理"),
	REFUNDING("2", "退款中"),
	REFUND_SUCCESS("3", "退款成功"),
	REFUND_PART("4", "部分退款"),
	REFUND_FAILD("5", "退款失败");

    private String code;
    private String msg;

    private static Map<String, RefundStatusEnum> map;

    RefundStatusEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, RefundStatusEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static RefundStatusEnum get(String code) {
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

    public static Map<String, RefundStatusEnum> getList() {
        return map;
    }
}
