package com.sunyard.woopay.service.channel.cpcn.dto.agPayNotify2818;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 聚合支付结果通知请求参数体
 * @date 2021-07-30 14:51:27
 * @Version 1.0
 */
@Data
public class AgPayNotifyReqBody {

	/**
	 * 机构编号
	 */
	@XStreamAlias("InstitutionID")
	private String institutionID;

	/**
	 * 支付订单号
	 */
	@XStreamAlias("PaymentNo")
	private String paymentNo;

	/**
	 * 支付方式
	 * 10=微信扫码支付
	 * 11=微信反扫支付
	 * 12=微信公众号支付
	 * 13=微信 app 支付
	 * 20=支付宝扫码支付
	 * 21=支付宝反扫支付
	 * 22=支付宝公众号支付
	 * 23=支付宝 app 支付
	 * 30=银联扫码支付
	 * 31=银联反扫支付
	 * 33=银联 APP 支付
	 * 34=银联 H5 支付
	 * 35=移动大额支付
	 * 36=银联手机 Pay
	 * 40=聚合扫码支付
	 * 43=手机网银 APP 支付
	 * 44=手机网银 H5 支付
	 */
	@XStreamAlias("PaymentWay")
	private String paymentWay;

	/**
	 * 状态：
	 * 20=支付成功
	 * 30=支付失败
	 */
	@XStreamAlias("Status")
	private String status;

	/**
	 * 支付账户类型：
	 * 10=余额
	 * 20=借记卡
	 * 30=信用卡
	 * 40=未知
	 */
	@XStreamAlias("CardType")
	private String cardType;


	/**
	 * 支付金额，单位：分
	 */
	@XStreamAlias("Amount")
	private long amount;

	/**
	 * 优惠金额，单位：分
	 */
	@XStreamAlias("CouponAmount")
	private long couponAmount;

	/**
	 * 支付平台收到银行通知时间,
	 * 格式::yyyyMMddHHmmss
	 * 如：20110712080808
	 */
	@XStreamAlias("BankNotificationTime")
	private String bankNotificationTime;

	/**
	 * 支付回单流水号
	 */
	@XStreamAlias("BankTraceNo")
	private String bankTraceNo;

	/**
	 * 付款用户在商户注册的 ID
	 */
	@XStreamAlias("PayerID")
	private String payerId;

	/**
	 * 响应代码
	 */
	@XStreamAlias("ResponseCode")
	private String responseCode;

	/**
	 * 响应消息
	 */
	@XStreamAlias("ResponseMessage")
	private String responseMessage;


}
