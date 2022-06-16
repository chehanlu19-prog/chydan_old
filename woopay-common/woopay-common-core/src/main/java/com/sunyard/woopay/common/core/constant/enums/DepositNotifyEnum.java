package com.sunyard.woopay.common.core.constant.enums;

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

	/**
	 * 判断资方通知的类型是否是下列三种
	 * 资方通知的类型 2， 3，5
	 * @param code
	 * @return
	 */
	public static boolean judgeFunder(String code){
		if (DepositNotifyEnum.OVERDUE_DEDUCTION.getCode().equals(code) ||
		 DepositNotifyEnum.BUY_OFF_DEDUCTION.getCode().equals(code) ||
		DepositNotifyEnum.RECHARGE.getCode().equals(code)){
			return true;
		}
		return false;
	}

	/**
	 * 类型为3，5通知平台记账
	 * @param code
	 * @return
	 */
	public static boolean notifyPlat(String code){
		if (DepositNotifyEnum.BUY_OFF_DEDUCTION.getCode().equals(code) ||
				DepositNotifyEnum.RECHARGE.getCode().equals(code)){
			return true;
		}
		return false;
	}

}
