package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 对账处理状态请枚举
 */
public enum ReconHandlerStatusEnum implements EnumAware {

	WAIT("00", "待处理"),
	EXECING("01", "处理中"),
    SUCCESS("02", "处理成功"),
	FAILD("03", "处理失败");

    private String code;
    private String msg;

    private static Map<String, ReconHandlerStatusEnum> map;

    ReconHandlerStatusEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, ReconHandlerStatusEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static ReconHandlerStatusEnum get(String code) {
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

    public static Map<String, ReconHandlerStatusEnum> getList() {
        return map;
    }
}
