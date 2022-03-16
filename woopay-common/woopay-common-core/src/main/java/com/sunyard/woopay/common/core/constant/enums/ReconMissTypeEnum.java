package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 通道对账差错枚举
 */
public enum ReconMissTypeEnum implements EnumAware {

	PLAT_EXIST("00", "我方多"),
	GALLERY_EXIST("01", "他方多"),
    DIFF("02", "比对不一致");

    private String code;
    private String msg;

    private static Map<String, ReconMissTypeEnum> map;

    ReconMissTypeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, ReconMissTypeEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static ReconMissTypeEnum get(String code) {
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

    public static Map<String, ReconMissTypeEnum> getList() {
        return map;
    }
}
