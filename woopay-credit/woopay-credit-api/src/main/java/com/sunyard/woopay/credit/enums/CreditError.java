package com.sunyard.woopay.credit.enums;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * @Description api校验异常
 * @Author zhangxin
 * @Date 2020/2/25 17:06
 * @Version 1.0
 */
public enum CreditError implements EnumAware {

	IOU_EXIST("A10010001", "该订单已经生成借据"),
	QUERY_RULEDETAIL_FAILD("A10010002", "根据规则号生成查询分期规则明细失败"),
	RULE_CACL_FAILD("A10010003", "分期规则计算异常"),
	CREATE_REPAYMENT_FAILD("A10010004", "生成借据及还款计划失败"),
	DEDUCT_FAILD("A10010005", "放款通知扣除额度失败"),
	NOT_FUND_REPAYMENT("A10010006", "未查询到还款计划"),
	LOAN_NOTICE_FUNDER_FAILD("A10010007", "放款通知资方失败"),
	LOAN_NOTICE_EXECPTION("A10010008", "放款通知异常"),
	NOT_FUND_IOU_INFO("A10010009", "未查询到借据"),
	IOU_ALREADY_REFUND("A10010010", "该笔订单已经退款成功"),
	NOT_REFUNDING_REPAYMENT("A10010011", "还有退款中的还款订单"),
	RECOVERY_QUOTA_FAILD("A10010012", "恢复额度失败"),
	UPDATE_REPAYMENT_FAILD("A10010013", "更新还款计划失败"),
	UPDATE_IOU_FAILD("A10010014", "更新借据失败"),
	NOTIFY_FUNDER_FAILD("A10010015", "通知资方失败"),
	NOT_FUND_CREDIT("A10010016", "没有查询到授信信息"),
	FREEZE_QUOTA_FAILD("A10010017", "冻结额度失败"),
	BORROW_APPLY_FAILD("A10010018", "借款申请失败"),
	HAS_BEEN_REPAID("A10010019", "该笔订单已还款，无需重复还款"),
	UPDATE_ORDER_INFO_FAILD("A10010020", "更新源订单信息失败"),

	;
	private String code;
	private String msg;

	CreditError(String code, String name) {
		this.code = code;
		this.msg = name;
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
