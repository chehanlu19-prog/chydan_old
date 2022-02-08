package com.sunyard.woopay.service.message.constant.enums;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * @Description api校验异常
 * @Author zhangxin
 * @Date 2020/2/25 17:06
 * @Version 1.0
 */
public enum ParamExceptionEnum implements EnumAware {

    LACK_EVENT_ID("LACK_EVENT_ID", "必须输入事件编号(eventId)"),
    LACK_SYSTEM_ID("LACK_SYSTEM_ID", "必须输入系统编号(systemId)"),
    LACK_MESSAGE_CONTENT("LACK_MESSAGE_CONTENT", "必须输入消息内容(content)"),
    LACK_DESTINATION("LACK_DESTINATION", "动态路由目标必须输入目标地址(eventParam.address)"),
    LACK_VERSION("LACK_VERSION", "必须输入服务版本号(version)"),
    LACK_BIZ_CONTENT("LACK_BIZ_CONTENT", "必须输入业务参数(bizContent)"),
    LACK_SIGN("LACK_SIGN", "必须输入签名(sign)"),
    ILLEGAL_EVENT_ID("ILLEGAL_EVENT_ID", "非法的事件编号(eventId)"),
    ILLEGAL_REQ_TIME("ILLEGAL_REQ_TIME", "非法的请求时间(HHmmss)"),
    ILLEGAL_SIGN_TYPE("ILLEGAL_SIGN_TYPE", "非法的签名类型(signType)"),
    ILLEGAL_VERSION("ILLEGAL_VERSION", "非法的服务版本(version)"),
    AUTH_SIGN("AUTH_SIGN", "签名验证未通过"),
    AUTH_CORP_SECRET("AUTH_CORP_SECRET", "企业尚未申请密钥"),;
    private String code;
    private String msg;

    ParamExceptionEnum(String code, String name) {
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
