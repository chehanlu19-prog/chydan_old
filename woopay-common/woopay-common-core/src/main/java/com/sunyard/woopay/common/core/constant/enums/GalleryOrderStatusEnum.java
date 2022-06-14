package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 通道支付状态枚举
 */
public enum GalleryOrderStatusEnum implements EnumAware {

    WAIT_PAY("1", "待支付"),
	PAYTING("2", "支付中"),
	PAY_SUCCESS("3", "已支付"),
	PAY_FAILD("4", "支付失败"),
	PAY_CLOSE("5", "订单关闭");

    private String code;
    private String msg;

    private static Map<String, GalleryOrderStatusEnum> map;

    GalleryOrderStatusEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, GalleryOrderStatusEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static GalleryOrderStatusEnum get(String code) {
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

    public static Map<String, GalleryOrderStatusEnum> getList() {
        return map;
    }
}
