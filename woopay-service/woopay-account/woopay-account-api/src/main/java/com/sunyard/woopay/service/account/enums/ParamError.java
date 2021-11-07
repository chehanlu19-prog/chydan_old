package com.sunyard.woopay.service.account.enums;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/9 0009 10:34
 * @Description: 错误码
 */
public enum ParamError implements EnumAware {

    ILLEGAL_USER_TYPE("ILLEGAL_USER_TYPE", "非法的用户类型"),
    MUST_BIZ_SYS_ID("MUST_BIZ_SYS_ID", "缺少必输的业务系统编号"),
    MUST_SRC_TRANS_ID("MUST_SRC_TRANS_ID", "缺少必输的平台交易流水号"),
    MUST_SRC_MCH_TRANS_ID("MUST_SRC_MCH_TRANS_ID", "缺少必输的商户平台交易流水号"),
    MUST_APPLYID_REQAPPLYID("MUST_APPLYID_REQAPPLYID", "请求进件申请编号与平台进件编号，请选择任一必输"),
    MUST_EXTRA_PARAMS("MUST_EXTRA_PARAMS", "缺少必输的扩展参数"),


    MUST_WITHDRAWALSID_REQWITHDRAWALSID("MUST_WITHDRAWALSID_REQWITHDRAWALSID", "请求提现订单号与平台提现订单号号，请选择任一必输"),
    ;

    private String code;
    private String msg;

    ParamError(String code, String name) {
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
