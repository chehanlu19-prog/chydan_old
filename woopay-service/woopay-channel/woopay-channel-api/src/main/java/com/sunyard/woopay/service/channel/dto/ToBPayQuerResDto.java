package com.sunyard.woopay.service.channel.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author hongfu
 * @version 1.0
 * @date 2021/7/8 10:23
 */
@Data
public class ToBPayQuerResDto {
	/**
	 * 机构编号
	 */
	private String orgId;

	/**
	 *  支付交易流水号
	 */
	private String paymentNo;

	/**
	 * 付款银行标识，参考《银行编码表》
	 */
	private String bankID;

	/**
	 * 支付金额，单位：元
	 */
	private BigDecimal amount;

	/**
	 * 可退款金额，单位：元
	 */
	private BigDecimal refundAmount;

	/**
	 * 分账模式：默认按 10=不分帐处理
	 * 10=不分帐
	 * 20=按比例分账
	 * 30=按金额分账
	 */
	private String splitType;

	/**
	 * 分账结果：
	 * SplitType=10（不分帐）时该字段为空
	 * SplitType=20（按比例分账），多个结算
	 * 标识，格式
	 * 0001_500000_500,0002_100000_100,
	 * 0003_400000_400 格式说明 结算标识
	 * _分账比例（百万分比）_分账金额（分）
	 * SplitType=30（按金额分账），多个结算
	 * 标识，格式
	 * 0001_5000,0002_1000,0003_400 格式
	 * 说明：结算标识_分账金额（分）
	 */
	private String splitResult;

	/**
	 * 备注
	 */
	private String remark;

	/**
	 * 状态：
	 * 10=未支付
	 * 15=待支付（已生成二维码）
	 * 20=已支付
	 * 40=支付失败
	 */
	private String status;

	/**
	 * 银行通知时间格式:20110118090808
	 */
	private String bankNotificationTime;


	/**
	 * 付款方账户名称
	 */
	private String payerAccountName;

	/**
	 * 付款方账号
	 */
	private String payerAccountNumber;

	/**
	 * 分支行
	 */
	private String payerBranchName;

	/**
	 * 省份
	 */
	private String payerProvince;

	/**
	 * 城市
	 */
	private String payerCity;

	/**
	 * 支付回单流水号
	 */
	private String bankTraceNo;

	/**
	 * 订单类型21-B2C22-B2B
	 */
	private String orderType;

	/**
	 * 卡类型
	 * 01-借记卡
	 * 02-贷记卡
	 */
	private String cardType;

	/**
	 * 付款人手续费，单位：元
	 */
	private BigDecimal payerFee;
}
