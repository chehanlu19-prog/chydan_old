package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 支付状态请枚举
 */
public enum ReconProcessStatusEnum implements EnumAware {

	EXEC_WAIT("00", "未执行"),
	EXECING("01", "执行中"),
    EXEC_SUCCESS("02", "执行成功"),
	EXEC_FAILD("03", "执行失败"),
	EXEC_ERROR("04", "存在差错");

    private String code;
    private String msg;

    private static Map<String, ReconProcessStatusEnum> map;

    ReconProcessStatusEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, ReconProcessStatusEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static ReconProcessStatusEnum get(String code) {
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

    public static Map<String, ReconProcessStatusEnum> getList() {
        return map;
    }
}
