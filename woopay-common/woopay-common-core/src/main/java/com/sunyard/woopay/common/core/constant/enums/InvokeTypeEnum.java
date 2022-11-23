package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 客户操作流水调用状态枚举值
 */
public enum InvokeTypeEnum implements EnumAware {

    REAL_NAME_AUTH("00", "实名认证"),
	FACE_RECOGN("01", "人脸识别"),
	FULL_PAYMENT("02", " 全额付"),
	STAGE_PAYMENT("03", " 四次付"),
	ADMIN("04", "准入"),

    PHONE_UPD("06", "手机号修改"),

	DEPOSIT_NOTIFY("05","保证金通知"),
	LOAN_DENY("07","收买撤销通知"),

	USER_LOGIN("08","用户登录"),
    QUERY_WITHDRAW("09","资方查询充值提现结果"),
    QUERY_ACCT("10","资方查询账户信息"),
    QUERY_BANKCARD("11","资方查询绑定银行卡信息"),



	APPLET_TO_PAY("00","小程序调支付"),
	PAY_TO_RISK("01","支付调风控"),
	FUSHEN_TO_CHYDAN("02","富盛调拆蛋"),
	CHYDAN_TO_FUSHEN("03","拆蛋调富盛"),

	INVOKE_SUCC("00","调用成功"),
	INVOKE_FAILD("01","调用失败");

    private String code;
    private String msg;

    private static Map<String, InvokeTypeEnum> map;

    InvokeTypeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, InvokeTypeEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static InvokeTypeEnum get(String code) {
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

    public static Map<String, InvokeTypeEnum> getList() {
        return map;
    }
}
