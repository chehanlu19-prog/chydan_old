package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 还款状态枚举
 */
public enum CreditTemplateTypeEnum implements EnumAware {

    PENGING_REPAY("00", "待付款提醒"),
	OVERDUE_WARN("01", "逾期预警"),
	OVERDUE_NOTIFY("02", "逾期通知"),
	EXPIRE_REPAY("03", "到期提醒");;

    private String code;
    private String msg;

    private static Map<String, CreditTemplateTypeEnum> map;

    CreditTemplateTypeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, CreditTemplateTypeEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static CreditTemplateTypeEnum get(String code) {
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

    public static Map<String, CreditTemplateTypeEnum> getList() {
        return map;
    }
}
