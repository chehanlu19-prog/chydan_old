package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 通知类型枚举
 */
public enum CreditReissueModeEnum implements EnumAware {

    APPLET("00", "小程序通知"),
	PHONE("01", "短信通知"),
    LOAN_NOTIFY_FUNDER("03","放款通知资方"),
	MCH_REFUND_NOTIFY_FUNDER("04","商户退款通知资方"),
	CUST_REFUND_NOTIFY_FUNDER("05","客户退款通知资方"),
	REPAY_NOTIFY_FUNDER("06","还款通知资方");

    private String code;
    private String msg;

    private static Map<String, CreditReissueModeEnum> map;

    CreditReissueModeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, CreditReissueModeEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static CreditReissueModeEnum get(String code) {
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

    public static Map<String, CreditReissueModeEnum> getList() {
        return map;
    }
}
