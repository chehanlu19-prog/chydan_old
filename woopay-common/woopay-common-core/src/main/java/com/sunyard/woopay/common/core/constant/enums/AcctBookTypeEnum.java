package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 资方垫资状态枚举
 */
public enum AcctBookTypeEnum implements EnumAware {

    RECV_BOOK("01", "余额账簿"),
	REFUND_PRE_BOOK("02", "退款备付金账簿"),
	MKT_BOOK("03", "营销账簿"),
	PLAT_BOOK("04", "服务费账簿"),
	FUNDER_BOOK("05", "资方账簿"),
    FREE_BOOK("06", "冻结账簿"),
    PEND_BOOK("07", "在途账簿"),
    CHANNEL_FEE_BOOK("08", "通道手续费账簿");

    private String code;
    private String msg;

    private static Map<String, AcctBookTypeEnum> map;

    AcctBookTypeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, AcctBookTypeEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static AcctBookTypeEnum get(String code) {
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

    public static Map<String, AcctBookTypeEnum> getList() {
        return map;
    }
}
