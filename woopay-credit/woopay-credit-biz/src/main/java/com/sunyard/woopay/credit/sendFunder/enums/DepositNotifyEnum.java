package com.sunyard.woopay.credit.sendFunder.enums;

/**
 * @author taoye
 * @version 1.0
 * @desc 保证金通知类型
 * @date 2022/5/5 11:11
 */
public enum DepositNotifyEnum implements EnumAware {
	FORZEN("1", "冻结"),
	OVERDUE_DEDUCTION("2", "回购（逾期抵扣）"),
	BUY_OFF_DEDUCTION("3", "撤销放款（收买撤销抵扣）"),
	UNFROZEN("4", "解冻"),
	RECHARGE("5", "充值"),
	BUY_OFF_UNFROZEN("6", "撤销放款退回（收买撤销解冻）");
	private String code;
	private String msg;

	@Override
	public String getCode() {
		return code;
	}

	@Override
	public String getMsg() {
		return msg;
	}

	DepositNotifyEnum(String code, String msg) {
		this.code = code;
		this.msg = msg;
	}

	public static DepositNotifyEnum getInstance(String code){

		DepositNotifyEnum depositNotify = null;
		DepositNotifyEnum[] values = DepositNotifyEnum.values();
		for (DepositNotifyEnum depositNotifyEnum:values){
			if (depositNotifyEnum.getCode().equals(code)){
				depositNotify = depositNotifyEnum;
			}
		}
		return depositNotify;
	}

}
