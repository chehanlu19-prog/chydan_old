package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 支付状态请枚举
 */
public enum ReconProcessNodeEnum implements EnumAware {

    DATA_SYS("10", "数据同步"),
    GALLERY_CICC_RECON("20", "中金通道对账"),
    ORDER_RECON("30", "订单对账"),
	ACCT_STATI("40", "账务统计"),
    ORGAN_BILL_PROD("50", "机构对账单生成");

    private String code;
    private String msg;

    private static Map<String, ReconProcessNodeEnum> map;

    ReconProcessNodeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, ReconProcessNodeEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static ReconProcessNodeEnum get(String code) {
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

    public static Map<String, ReconProcessNodeEnum> getList() {
        return map;
    }
}
