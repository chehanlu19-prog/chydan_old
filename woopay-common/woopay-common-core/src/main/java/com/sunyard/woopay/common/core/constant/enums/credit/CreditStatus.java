package com.sunyard.woopay.common.core.constant.enums.credit;

import com.sunyard.woopay.common.core.constant.enums.EnumAware;

public enum CreditStatus implements EnumAware {
    WAIT_CREDIT("WAIT_CREDIT", "待授信"),
    CREDITING("CREDITING", "授信中"),
    CREDIT_FUNDER_FAILD("CREDIT_FUNDER_FAILD", " 授信成功通知资金方失败"),
    CREDITED("CREDITED", " 已授信"),
    CREDIT_FAILD("CREDIT_FAILD", "授信失败"),
    CREDIT_FUNDER_SUCC("CREDIT_FUNDER_SUCC", " 授信成功通知资金方成功");

    private String code;

    private String name;

    private CreditStatus(String code, String name) {
        this.code = code;
        this.name = name;
    }

    @Override
    public String getCode() {
        return code;
    }

    @Override
    public String getMsg() {
        return null;
    }

}
