package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 *
 * 电子账簿状态枚举
 */
public enum AcctBookStatusEnum implements EnumAware {

    NORMAL("00", "正常","NORMAL"),
    FREEZE("01", "冻结","FREEZE"),
    NOT_IN("02", "禁止入账","BAN_INTER"),
    NOT_OUT("03", "禁止出账","BAN_OUT"),
    APPLY("04", "申请中","APPLYING"),
    CANCEL("05", "注销","CANCEL");

    private String code;
    private String msg;
    private String type;

    private static Map<String, AcctBookStatusEnum> map;

    AcctBookStatusEnum(String code, String name,String type) {
        this.code = code;
        this.msg = name;
        this.type=type;
        put(code, this);
    }

    public static void put(String code, AcctBookStatusEnum acctDrctnEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, acctDrctnEnum);
    }

    public static AcctBookStatusEnum get(String code) {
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

    public String getType() {
        return type;
    }
}
