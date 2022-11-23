package com.sunyard.woopay.exchange.enums;


import com.sunyard.woopay.common.core.util.enums.EnumAware;

 /**
  * @Description 
  *   @Author lvzhen
  *   @Date 2022/10/25 10:38:27
  *  @version 1.0
  */
public enum TransMessageEnum implements EnumAware {


	 FULL_PAY_CUST_NOT_CREDIT("FULL_PAY_CUST_NOT_CREDIT", "综合资质不足，请全款支付"),
	 FULL_PAY_MCH_QUOTA_NOT_ENOUGH("MCH_QUOTA_NOT_ENOUGH", "综合资质不足，请全款支付"),
	 FULL_PAY_BORROW_FAILED("FULL_PAY_BORROW_FAILED", "综合资质不足，请全款支付"),
	 FULL_PAY_CHECK_FAILED("FULL_PAY_CHECK_FAILED", "综合资质不足，请全款支付"),

	;

	private String code;
	private String msg;

	TransMessageEnum(String code, String msg) {
		this.code = code;
		this.msg = msg;
	}

	public static String transMsg(String str, String msg) {
		TransMessageEnum[] versionTypes = TransMessageEnum.values();
		for (TransMessageEnum item : versionTypes) {
			if (item.getCode().equals(str)) {
				return item.getMsg();
			}
		}
		return msg;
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
