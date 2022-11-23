package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 信贷状态枚举值
 */
public enum CreditStatusEnum implements EnumAware {

    WAIT_CREDIT("00", "待授信"),
	CREDITING("01", "授信中"),
	CREDIT_FUNDER_FAILD("02", " 授信成功通知资金方失败"),
	CREDITED("03", " 已授信"),
	CREDIT_FAILD("04", "授信失败"),
	CREDIT_FUNDER_SUCC("05", " 授信成功通知资金方成功"),
	UNDELETED("0","未删除"),
    DELETED("1","已删除");


    private String code;
    private String msg;

    private static Map<String, CreditStatusEnum> map;

    CreditStatusEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, CreditStatusEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static CreditStatusEnum get(String code) {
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

    public static Map<String, CreditStatusEnum> getList() {
        return map;
    }
}
