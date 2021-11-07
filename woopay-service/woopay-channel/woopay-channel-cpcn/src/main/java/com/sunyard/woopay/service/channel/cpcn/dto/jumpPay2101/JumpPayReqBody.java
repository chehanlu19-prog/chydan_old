package com.sunyard.woopay.service.channel.cpcn.dto.jumpPay2101;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author hwx
 * @program: woopay
 * @description: 跳转支付参数体
 */
@Data
public class JumpPayReqBody {

	/**
	 * 机构编号
	 */
	@XStreamAlias("InstitutionID")
	private String institutionID;

	/**
	 * 支付交易流水号
	 */
	@XStreamAlias("PaymentNo")
	private String paymentNo;

	/**
	 * 跳转前来源:10=App 20=H5 30=公众号 40=小程序
	 */
	@XStreamAlias("RedirectSource")
	private String redirectSource;

	/**
	 * 支付方式
	 */
	@XStreamAlias("PayWay")
	private String payWay;

	/**
	 * 支付类型 30=手机网银 31=微信 32=支付宝 33=银联 34=Apple Pay35=Android Pay
	 */
	@XStreamAlias("PayType")
	private String payType;

	/**
	 * 发卡行 100=邮储 102=工行 手机网银或者信用卡指定分期且支付类别非支付
	 */
	@XStreamAlias("BankID")
	private String bankID;

	/**
	 * 订单金额
	 */
	@XStreamAlias("Amount")
	private long amount;

	/**
	 * 支付方式限制 10=不限  20=仅支持借记卡 30=仅支持贷记卡
	 */
	@XStreamAlias("LimitPay")
	private String  limitPay;

	/**
	 * 结算标识
	 */
	@XStreamAlias("SettlementFlag")
	private String settlementFlag;


	/**
	 * 平台名称
	 */
	@XStreamAlias("PlatformName")
	private String platformName;

	/**
	 * 商品名称
	 */
	@XStreamAlias("GoodsName")
	private String goodsName;

	/**
	 * 商品名称
	 */
	@XStreamAlias("ClientIP")
	private String clientIP;

	/**
	 * AppID（商户进件录入）
	 * 微信小程序、公众号、App 支付必填
	 */
	@XStreamAlias("AppID")
	private String appID;

	/**
	 * OpenID
	 * 微信：openid
	 * 支付宝：buyer_user_id （PayWay=50/51 必填）
	 */
	@XStreamAlias("OpenID")
	private String openID;

	/**
	 * 手续费收取模式：
	 * 10=商户贴息
	 * 20=持卡人付费
	 * 分期控制标识 20 时必填，且必须传为商户贴息
	 */
	@XStreamAlias("FeeMode")
	private String FeeMode;

	/**
	 * 银行卡号 分期控制标识 20 且支付类别非支付宝时银行卡
	 * 号必填
	 */
	@XStreamAlias("AccountNumber")
	private String accountNumber;

	/**
	 * 失效时间 单位：分钟  默认 10分钟  5-120分钟
	 */
	@XStreamAlias("ExpirePeriod")
	private long  expirePeriod;

}
