package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 支付状态请枚举
 */
public enum OrderStatusEnum implements EnumAware {

    WAIT_PAY("1", "已下单"),
    PAYING("2", "支付中"),
    PAY_SUCCESS("3", "支付成功"),
	PAY_FAILD("4", "支付失败"),
    PAY_CANCEL("5", "已取消"),
    REFUNDING("6", "退款中"),
    REFUND_SUCCESS("7", "退款成功");

    private String code;
    private String msg;

    private static Map<String, OrderStatusEnum> map;

    OrderStatusEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, OrderStatusEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static OrderStatusEnum get(String code) {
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

    public static Map<String, OrderStatusEnum> getList() {
        return map;
    }
}
