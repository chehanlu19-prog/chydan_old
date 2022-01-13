package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 通知状态枚举
 */
public enum CreditReissueTypeEnum implements EnumAware {

    FAILD("0", "失败"),
	SUCCESS("1", "成功");

    private String code;
    private String msg;

    private static Map<String, CreditReissueTypeEnum> map;

    CreditReissueTypeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, CreditReissueTypeEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static CreditReissueTypeEnum get(String code) {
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

    public static Map<String, CreditReissueTypeEnum> getList() {
        return map;
    }
}
