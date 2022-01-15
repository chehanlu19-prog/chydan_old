package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 还款状态枚举
 */
public enum CreditBillStatusEnum implements EnumAware {

    CREDITED("0", "已生成"),
	LOANED("1", "已放款"),
//	LOAN_NOTIFY_SUCCESS("2", "已放款，通知资方成功"),
//	LOAN_NOTIFY_FAIL("3", "已放款，通知资方失败"),
    PART_REPAY("4", "部分还款"),
	REPAID("5", "已还款"),
	REFUND_SUCCESS("6", "退款成功");
//	MCH_REFUND_NOTIFY_SUCCESS("7", "商户退款成功，通知资方成功"),
//	MCH_REFUND_NOTIFY_FAIL("8", "商户退款成功，通知资方失败"),
//	CUST_REFUND_NOTIFY_SUCCESS("9", "客户已退款，通知资方成功"),
//	CUST_REFUND_NOTIFY_FAIL("10", "客户已退款，通知资方失败");

    private String code;
    private String msg;

    private static Map<String, CreditBillStatusEnum> map;

    CreditBillStatusEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, CreditBillStatusEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static CreditBillStatusEnum get(String code) {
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

    public static Map<String, CreditBillStatusEnum> getList() {
        return map;
    }
}
