package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 绑定账户枚举
 */
public enum SettleAcctEnum implements EnumAware {

    NORMAL("1", "正常"),
    UNBUND("2", "已解绑"),

    ACCT_TYPE_PAY("P", "绑卡支付"),
    ACCT_TYPE_WITHDRAWAL("W", "提现绑卡");

    private String code;
    private String msg;

    private static Map<String, SettleAcctEnum> map;

    SettleAcctEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, SettleAcctEnum settleAcctEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, settleAcctEnum);
    }

    public static SettleAcctEnum get(String code) {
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
