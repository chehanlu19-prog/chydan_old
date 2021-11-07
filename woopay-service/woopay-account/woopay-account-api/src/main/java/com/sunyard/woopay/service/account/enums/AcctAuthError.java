package com.sunyard.woopay.service.account.enums;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/9 0009 10:34
 * @Description: 错误码
 */
public enum AcctAuthError implements EnumAware {
    INVALID_BIZSYS_ID("INVALID_BIZSYS_ID", "无效的业务系统编号"),
    INVALID_USER_ID("INVALID_USER_ID", "无效的用户编号"),
    INVALID_ACCTROUTE_ID("INVALID_ACCTROUTE_ID", "无效的账户路由编号"),
    BIZSYS_STATE_CLOSE("BIZSYS_STATE_CLOSE", "业务系统状态未开启"),
    INVALID_ACCOUNTSYS_ID("INVALID_ACCOUNTSYS_ID", "无效的账户系统编号"),
    ACCOUNTSYS_STATE_CLOSE("ACCOUNTSYS_STATE_CLOSE", "账户系统状态未开启"),
    ACCOUNT_ROUTE_NOT_CONFIGURED("ACCOUNT_ROUTE_NOT_CONFIGURED", "未配置账户路由"),
    ACCOUNT_ROUTE_STATE_CLOSE("ACCOUNT_ROUTE_STATE_CLOSE", "账户路由状态未开启"),

    PERSON_ACCTROUTE_NOT_SUPPORT("PERSON_ACCTROUTE_NOT_SUPPORT", "个人用户不支持配置默认账户路由"),
    DEFAULT_ACCTROUTE_NOT_CONFIGURED("DEFAULT_ACCTROUTE_NOT_CONFIGURED", "默认账户路由未配置"),
    USER_ACCTROUTE_NOT_CONFIGURED("USER_ACCTROUTE_NOT_CONFIGURED", "商户默认账户路由未配置"),
    BIZSYS_DEFAULT_ACCTROUTE_NOT_CONFIGURED("BIZSYS_DEFAULT_ACCTROUTE_NOT_CONFIGURED", "业务系统的默认账户路由未配置"),
//    BIZSYS_BALANCE_NOT_CONFIGURED("BIZSYS_BALANCE_NOT_CONFIGURED", "业务系统担保电子账簿未配置"),
    BIZSYS_TXN_BALANCE_NOT_CONFIGURED("BIZSYS_TXN_BALANCE_NOT_CONFIGURED", "平台交易手续费电子账簿未配置"),
    BIZSYS_BALANCE_NOT_CONFIGURED("BIZSYS_BALANCE_NOT_CONFIGURED", "电子账簿未配置"),
    BIZSYS_WITHDRAWAL_BALANCE_NOT_CONFIGURED("BIZSYS_WITHDRAWAL_BALANCE_NOT_CONFIGURED", "平台提现手续费电子账簿未配置"),
    BALANCE_NOT_EXIST("BALANCE_NOT_EXIST", "用户电子账簿不存在"),
    BALANCE_STATE_CLOSE("BALANCE_STATE_CLOSE", "用户电子账簿暂不可用"),
    BALANCE_PASSWORD_ERROR("BALANCE_PASSWORD_ERROR", "电子账簿原交易授权码不正确")
    ;
    private String code;
    private String msg;

    AcctAuthError(String code, String name) {
        this.code = code;
        this.msg = name;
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
