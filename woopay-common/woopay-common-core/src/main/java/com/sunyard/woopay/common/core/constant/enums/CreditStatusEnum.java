package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 信贷状态枚举值
 */
public enum CreditStatusEnum implements EnumAware {

    MCH_TYPE("M", "商户"),
    CUST_TYPE("C", "客户"),
    FREEZE("00", "冻结"),
	DISMISS("01", "解除冻结"),
    DEDUCT("02", "扣除"),
    RECOVER("03", "恢复"),
    WAIT_CREDIT("00", "待授信"),
	CREDITING("01", "授信中"),
	CREDIT_FUNDER_FAILD("02", " 授信成功通知资金方失败"),
	CREDITED("03", " 已授信"),
	CREDIT_FAILD("04", "授信失败"),
	CREDIT_FUNDER_SUCC("05", " 授信成功通知资金方失败");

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
