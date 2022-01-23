package com.sunyard.woopay.service.channel.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;

/**
 * @ClassName PayApiDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 交易API请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 11:02
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "支付API请求参数")
public class PayApiDto {

    @ApiModelProperty(value = "交易流水号")
    private String txSN;
	@ApiModelProperty(value = "业务订单号")
	private String orderNo;
    @ApiModelProperty(value = "付款用户 ID")
    private String payerUserID;
    @ApiModelProperty(value = "收款用户 ID")
    private String payeeUserID;
    @ApiModelProperty(value = "收款用户账号")
    private String payeeAccountNumber;
	@ApiModelProperty(value = "交易失效时间 扫码支付默认为 24 小时（24*60分钟），单位：分钟")
	private String expirePeriod;
	/**
	 * 支付方式:
	 * 00=余额支付，10=快捷支付，80-跳转支付
	 */
	@ApiModelProperty(value = "支付方式")
    private String paymentWay;
    @ApiModelProperty(value = "支付金额 单位：元")
    private String amount;
    @ApiModelProperty(value = "订单优惠标记(使用代金券或立减优惠功能必填)")
    private String goodsTag;
    @ApiModelProperty(value = "商品名称")
    private String goodsName;
    @ApiModelProperty(value = "平台名称")
    private String platformName;
    @ApiModelProperty(value = "用户 IP，PaymentWay=80 必填")
    private String clientIP;
    @ApiModelProperty(value = "是否有后续分账，1-否(默认)，2-是")
    private String hasSubsequentSplit;
    @ApiModelProperty(value = "后台通知地址 商户上传以这个地址为准，商户未上传以机构配置后台通知为准")
    private String noticeURL;
    @ApiModelProperty(value = "备注，Payment=30 且是对公支付业务时,必传")
    private String remark;
    @ApiModelProperty(value = "实时扣收手续费挂账的结算标识")
    private String deductionSettlementFlag;
	/**
	 * 支付方式选择域 支付方式：10 时必填
	 */
	@ApiModelProperty(value = "是否需要短信验证，0-不需要，1-需要")
    private String sMSVerification;
    @ApiModelProperty(value = "快捷绑定流水号")
    private String bindingTxSN;
	/**
	 * 跳转支付选择域 PaymentWay=80 必填
	 */
    @ApiModelProperty(value = "跳转前来源 10=App,20=H5,30=公众号,40=小程序")
    private String redirectSource;
	/**
	 * 支付类型
	 * 30=手机网银
	 * 31=微信
	 * 32=支付宝
	 * 33=银联
	 * 34=Apple Pay
	 * 35=Android Pay
	 */
	@ApiModelProperty(value = "支付类型")
	private String payType;
	/**
	 * 支付方式
	 * 45=H5 支付（PayType=30、31、32、33）
	 * 46=APP 支付（PayType=30、31、 32、33）
	 * 47=手机迷你付（PayType=33）
	 * 48=手机 Pay（PayType=34、35）
	 * 50=JSAPI(PayType=31、32）
	 * 51=小程序支付（PayType=31）
	 */
	@ApiModelProperty(value = "支付方式")
    private String payWay;
	/**
	 * PayType=30 时必填
	 * InstallmentType=20 时必填（支付宝分期不需要填）
	 */
    @ApiModelProperty(value = "发卡行")
    private String redirectPayBankID;
	/**
	 * 支付方式限制：
	 * 10=不限定(默认值)
	 * 20=仅支持借记卡
	 * 30=仅支持贷记卡
	 * (PayType=30、PayWay=45/46 时可用，并且不为空）
	 */
	@ApiModelProperty(value = "支付方式限制")
    private String limitPay;
	/**
	 * AppID（商户进件录入）
	 * 微信必填 PayType=31
	 * 支付宝选填（支付宝直连必填）
	 */
    @ApiModelProperty(value = "AppID（商户进件录人）")
    private String subAppID;
	/**
	 * 用户 ID
	 * 微信：openid
	 * 支付宝：buyer_user_id
	 * （PayWay=50/51 必填）
	 */
	@ApiModelProperty(value = "用户 ID")
    private String subOpenID;
	/**
	 * 分期控制标识
	 * 10-不指定分期
	 * 20-指定分期
	 * PayType=32、33，PayWay=45-H5 支付时必填
	 */
    @ApiModelProperty(value = "分期控制标识")
    private String installmentType;
	/**
	 * 手续费收取模式：
	 * 10=商户贴息
	 * 20=持卡人付费
	 * InstallmentType=20 时必填
	 */
	@ApiModelProperty(value = "手续费收取模式")
    private String feeMode;
    @ApiModelProperty(value = "支付类型为33,分期控制标识为20-指定分期必填")
    private String bankAccountNumber;
    @ApiModelProperty(value = "分期期数")
    private String numberOfInstallments;
    @ApiModelProperty(value = "分账结算域")
    private ArrayList<SplitItem> splitItemsList;
}
