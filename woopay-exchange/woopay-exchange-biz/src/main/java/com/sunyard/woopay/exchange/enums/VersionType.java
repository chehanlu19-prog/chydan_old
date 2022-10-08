package com.sunyard.woopay.exchange.enums;


import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * @version 1.0
 * @Description 版本信息
 * @Author lvzhen
 * @Date 2022/09/30 09:32:27
 */
public enum VersionType implements EnumAware {

	VERSION_V11("v1.1", "重构版本"),

	// 支付相关
	EXCHANGE_ORDER_FIRSTPAY_WX("/exchange/order/firstpay/wx", "v1.1"),
	EXCHANGE_ORDER_FULLPAY_WX("/exchange/order/fullpay/wx", "v1.1"),
	EXCHANGE_ORDER_REPAYMENT_WX("/exchange/order/repayment/wx", "v1.1"),
	EXCHANGE_ORDER_FIRSTPAY_FAST("/exchange/order/firstpay/fast", "v1.1"),
	EXCHANGE_ORDER_REPAYMENT_FAST("/exchange/order/repayment/fast", "v1.1"),
	EXCHANGE_ORDER_FULLPAY_FAST("/exchange/order/fullpay/fast", "v1.1"),
	EXCHANGE_ORDER_FIRSTPAY_RESULT_QUERY("/exchange/order/firstpay/result/query", "v1.1"),
	EXCHANGE_ORDER_REPAYMENT_RESULT_QUERY("/exchange/order/repayment/result/query", "v1.1"),
	EXCHANGE_ORDER_FULLPAY_RESULT_QUERY("/exchange/order/fullpay/result/query", "v1.1"),


	//订单相关
	EXCHANGE_ORDER_STATIC_PRECREATE("/exchange/order/static/precreate", "v1.1"),
	EXCHANGE_ORDER_PAY_UNIFIEDORDER("/exchange/order/pay/unifiedOrder", "v1.1"),
	EXCHANGE_ORDER_PAY_PAGING_QUERY("/exchange/order/pay/paging/query", "v1.1"),
	EXCHANGE_CUST_WAITREPAY_GETWAITPAYAMOUNT("/exchange/cust/waitrepay/getWaitPayAmount", "v1.1"),
	EXCHANGE_ORDER_PAY_ADJUST("/exchange/order/pay/adjust", "v1.1"),
	EXCHANGE_ORDER_REPAYMENT_PRECREATE("/exchange/order/repayment/precreate", "v1.1"),
	EXCHANGE_ORDER_PAY_QUERYBYAPP("/exchange/order/pay/queryByApp", "v1.1"),
	EXCHANGE_ORDER_OVERDUE_PRECREATE("/exchange/order/overdue/precreate", "v1.1"),
	EXCHANGE_ORDER_REPAYMENT_ADJUST("/exchange/order/repayment/adjust", "v1.1"),
	EXCHANGE_ORDER_REPAYMENT_QUERY("/exchange/order/repayment/query", "v1.1"),
	EXCHANGE_ORDER_REFUND_APPLY("/exchange/order/refund/apply", "v1.1"),
	EXCHANGE_ORDER_PAY_QUERYBYPLATLIST("/exchange/order/pay/queryByPlatList", "v1.1"),
	EXCHANGE_ORDER_PAY_QUERYBYPLAT("/exchange/order/pay/queryByPlat", "v1.1"),

	//合同相关
	EXCHANGE_ORDER_CONTRACT_QUERYBYUSER("/exchange/order/contract/queryByUser", "v1.1"),

	;

	private String code;
	private String msg;

	VersionType(String code, String msg) {
		this.code = code;
		this.msg = msg;
	}

	public static String isNewApi(String str) {
		VersionType[] versionTypes = VersionType.values();
		for (VersionType item : versionTypes) {
			if (item.getCode().contains(str)) {
				return item.getMsg();
			}
		}
		return null;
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
