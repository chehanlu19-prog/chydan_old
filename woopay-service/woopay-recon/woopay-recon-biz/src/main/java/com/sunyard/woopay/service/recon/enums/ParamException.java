package com.sunyard.woopay.service.recon.enums;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * 参数校验异常
 * @author daoq.c
 * @date 2021-05-10 16:04:15
 */
public enum ParamException implements EnumAware {

    LACK_EVENT_ID("LACK_EVENT_ID", "必须输入事件编号(eventId)"),
    LACK_BOA_DATE("LACK_BOA_DATE", "必须输入事件编号(boaDate)"),
    LACK_SYSTEM_ID("LACK_SYSTEM_ID", "必须输入系统编号(systemId)"),
    ILLEGAL_EVENT_ID("ILLEGAL_EVENT_ID", "非法的事件编号(eventId)"),
	ILLEGAL_CHANNEL_ID("ILLEGAL_CHANNEL_ID", "非法的通道编号(channelParamId)");
    private String code;
    private String msg;

    ParamException(String code, String name) {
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
