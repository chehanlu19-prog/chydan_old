package com.sunyard.woopay.service.channel.cpcn.dto.agScanPay2811;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 扫码支付参数体
 * @date 2021-07-26 16:26:53
 * @Version 1.0
 */
@Data
public class ScanPayReqBody {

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
	 * 支付方式
	 */
	@XStreamAlias("PaymentWay")
	private String paymentWay;

	/**
	 * 订单金额
	 */
	@XStreamAlias("Amount")
	private long amount;

	/**
	 * 结算标识
	 */
	@XStreamAlias("SettlementFlag")
	private String settlementFlag;

	/**
	 * 分账模式
	 */
	@XStreamAlias("SplitType")
	private String splitType;

	/**
	 * 失效时间 单位：分钟  默认 10分钟  5-120分钟
	 */
	@XStreamAlias("ExpirePeriod")
	private long expirePeriod;

	/**
	 * 商品描述
	 * 测试环境交易状态返回规则：
	 * 商品描述字段填‘20’返回失败状态；其他返
	 * 回成功状态
	 */
	@XStreamAlias("Goods")
	private String goods;

	/**
	 * 可打折金额
	 * 单位：分 如果页面不填，
	 * 后台默认值为 0
	 */
	@XStreamAlias("DiscountAmount")
	private long discountAmount;

	/**
	 * 商品 ID，预留字段
	 */
	@XStreamAlias("ProductID")
	private String productID;

	/**
	 * 微信平台配置的商品标记，用于满减和优
	 * 惠券
	 */
	@XStreamAlias("GoodsTag")
	private String goodsTag;

	/**
	 * 备注
	 */
	@XStreamAlias("Remark")
	private String remark;

	/**
	 * 支付成功回调地址
	 */
	@XStreamAlias("PageUrl")
	private String returnUrl;

	/**
	 * 页面跳转方式
	 * PaymentWay=10-微信扫码时此字段为必填项，默认为公众号。
	 * 10=公众号
	 * 20=小程序
	 */
	@XStreamAlias("PageUrlType")
	private String pageUrlType;

	/**
	 * 取消支付跳转地址
	 */
	@XStreamAlias("CancelPageUrl")
	private String quitUrl;





}
