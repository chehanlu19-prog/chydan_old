package com.sunyard.woopay.common.core.util.enums;

/**
 * @Description api校验异常
 * @Author zhangxin
 * @Date 2020/2/25 17:06
 * @Version 1.0
 */
public enum ParamValidateError implements EnumAware {

    PARAM_LENGTH_ERROR("PARAM_LENGTH_ERROR", "参数【%s】的长度错误"),
    PARAM_ILLEGAL_CHARACTER("PARAM_ILLEGAL_CHARACTER", "参数【%s】存在非法字符"),
    PARAM_MISS_ERROR("PARAM_MISS_ERROR", "参数【%s】必输"),
    PARAM_ILLEGAL_NOT_AMT("PARAM_ILLEGAL_NOT_AMT", "参数【%s】必输是两位小数的金额"),
    PARAM_ILLEGAL_NOT_INTEGER("PARAM_ILLEGAL_NOT_INTEGER", "参数【%s】必须是非0正整数"),
    PARAM_ILLEGAL_INT_VALUE("PARAM_ILLEGAL_INT_VALUE", "参数【%s】值不符合要求"),
    PARAM_ILLEGAL_DATE_FORMAT("PARAM_ILLEGAL_DATE_FORMAT", "参数【%s】日期格式错误"),
    PARAM_ILLEGAL_FORMAT("PARAM_ILLEGAL_FORMAT", "参数【%s】格式错误"),
    PARAM_ILLEGAL("PARAM_ILLEGAL", "非法的参数【%s】"),
    PARAM_ILLEGAL_NOT_IN_RANGE("PARAM_ILLEGAL_NOT_IN_RANGE", "参数【%s】不在规定范围内"),;
    private String code;
    private String msg;

    ParamValidateError(String code, String name) {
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
