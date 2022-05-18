package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 *
 * 注册并申请证书状态
 */
public enum CertApplyStatusEnum implements EnumAware {

    APPLYING("0", "申请中"),
    ACTIVED("1", "激活"),
    REVOKE("-2", "吊销"),
	APPLY_FAILD("3", "申请失败");

    private String code;
    private String msg;

    private static Map<String, CertApplyStatusEnum> map;

    CertApplyStatusEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, CertApplyStatusEnum acctTrxScenesEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, acctTrxScenesEnum);
    }

    public static CertApplyStatusEnum get(String code) {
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
}
