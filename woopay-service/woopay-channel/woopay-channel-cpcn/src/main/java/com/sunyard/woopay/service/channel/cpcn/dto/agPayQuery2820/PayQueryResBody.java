package com.sunyard.woopay.service.channel.cpcn.dto.agPayQuery2820;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 支付结果响应体
 * @date 2021-07-29 20:00:00
 * @Version 1.0
 */
@Data
public class PayQueryResBody {

	/**
	 * 机构编号
	 */
	@XStreamAlias("InstitutionID")
	private String institutionId;

	/**
	 * 支付交易流水号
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
	 * 状态
	 * 10=未支付
	 * 20=支付成功
	 * 30=支付失败
	 * 40=订单已关闭
	 */
	@XStreamAlias("Status")
	private String status;


	/**
	 * 分账模式
	 */
	@XStreamAlias("SplitType")
	private String splitType;

	/**
	 * 分账结果
	 */
	@XStreamAlias("SplitResult")
	private String splitResult;

	/**
	 * 支付账户类型
	 * 10=余额
	 * 20=借记卡
	 * 30=信用卡
	 * 40=未知
	 */
	@XStreamAlias("CardType")
	private String cardType;

	/**
	 * 支付金额
	 */
	@XStreamAlias("Amount")
	private long amount;

	/**
	 * 可退款金额
	 */
	@XStreamAlias("RefundAmount")
	private long refundAmount;


	/**
	 * 可打折金额
	 */
	@XStreamAlias("DiscountAmount")
	private long discountAmount;


	/**
	 * 优惠金额
	 */
	@XStreamAlias("CouponAmount")
	private long couponAmount;

	/**
	 * 银行通知时间
	 */
	@XStreamAlias("BankNotificationTime")
	private String bankNotificationTime;

	/**
	 * 商品描述
	 */
	@XStreamAlias("Goods")
	private String goods;
	/**
	 * 员工编号
	 */
	@XStreamAlias("OperatorID")
	private String operatorId;
	/**
	 * 商户门店编号
	 */
	@XStreamAlias("StoreID")
	private String storeId;
	/**
	 * 终端设备id
	 */
	@XStreamAlias("TerminalId")
	private String terminalId;
	/**
	 * 付款人id
	 */
	@XStreamAlias("PayerID")
	private String payerId;
	/**
	 * 备注
	 */
	@XStreamAlias("Remark")
	private String remark;
	/**
	 * 兼容性展示，二级机构 ID 是否属于展
	 * 示 OpenID 的机构集合的展示，不属于
	 * 不展示
	 */
	@XStreamAlias("OpenID")
	private String openId;
	/**
	 * 第三方支付订单号  PaymentWay=40 时展示
	 */
	@XStreamAlias("ChannelNo")
	private String channelNo;
	/**
	 * 实际支付方式：PaymentWay=40 时展示
	 * 10=微信方式
	 * 20=支付宝方
	 */
	@XStreamAlias("ActualPayType")
	private String atualPayType;
	/**
	 * 支付回单流水号
	 */
	@XStreamAlias("BankTraceNo")
	private String bankTraceNo;
	/**
	 * 申码流水号
	 */
	@XStreamAlias("ApplyCodeNO")
	private String applyCodeNo;
	/**
	 * 实际支付方式为微信，支付时为微信的
	 * 子商户 appid 下用户唯一标识
	 */
	@XStreamAlias("SubOpenID")
	private String subOpenId;

	/**
	 * 付款人手续费
	 */
	@XStreamAlias("PayerFee")
	private String payerFee;

	/**
	 * 响应码
	 */
	@XStreamAlias("ResponseCode")
	private String responseCode;

	/**
	 * 响应信息
	 */
	@XStreamAlias("ResponseMessage")
	private String responseMessage;


}
