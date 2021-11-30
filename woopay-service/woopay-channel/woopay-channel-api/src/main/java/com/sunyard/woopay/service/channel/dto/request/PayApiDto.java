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
@ApiModel(value = "交易API请求参数")
public class PayApiDto {

    @ApiModelProperty(value = "机构编号")
    private String institutionID;
    @ApiModelProperty(value = "交易流水号")
    private String txSN;
    @ApiModelProperty(value = "业务订单号")
    private String orderNo;
    @ApiModelProperty(value = "终端用户 ID")
    private String terminalUserID;
    @ApiModelProperty(value = "付款用户 ID")
    private String payerUserID;
    @ApiModelProperty(value = "收款用户 ID")
    private String payeeUserID;
    @ApiModelProperty(value = "收款用户账号")
    private String payeeAccountNumber;
	/**
	 * 支付方式:
	 * 00=余额支付，02=信用支付，10=快捷支付
	 * 20=网银支付，30=代收支付，40=聚合支付(停止接入新商户)
	 * 42=条码支付，43-扫码预授权50=O2O，80-跳转支付
	 */
	@ApiModelProperty(value = "支付方式")
    private String paymentWay;
    @ApiModelProperty(value = "支付金额")
    private String amount;
    @ApiModelProperty(value = "交易失效时间")
    private String expirePeriod;
    @ApiModelProperty(value = "回调 URL 地址")
    private String pageURL;
    @ApiModelProperty(value = "订单优惠标记")
    private String goodsTag;
    @ApiModelProperty(value = "商品名称")
    private String goodsName;
    @ApiModelProperty(value = "平台名称")
    private String platformName;
    @ApiModelProperty(value = "用户 IP，PaymentWay=80 必填")
    private String clientIP;
    @ApiModelProperty(value = "是否有后续分账，1-否(默认)，2-是")
    private String hasSubsequentSplit;
    @ApiModelProperty(value = "后台通知地址")
    private String noticeURL;
    @ApiModelProperty(value = "备注，Payment=30 且是对公支付业务时,必传")
    private String remark;
    @ApiModelProperty(value = "实时扣收手续费挂账的结算标识")
    private String deductionSettlementFlag;
    @ApiModelProperty(value = "扩展域")
    private String extension;
	/**
	 * 支付方式选择域 支付方式：10 时必填
	 */
	@ApiModelProperty(value = "是否需要短信验证，0-不需要，1-需要")
    private String sMSVerification;
    @ApiModelProperty(value = "快捷绑定流水号")
    private String bindingTxSN;
    @ApiModelProperty(value = "分期期数")
    private String installmentPeriods;
    @ApiModelProperty(value = "手续费收取模式")
    private String interestType;
    @ApiModelProperty(value = "CVN2")
    private String cVN2;
    @ApiModelProperty(value = "有效期")
    private String validateDate;
    @ApiModelProperty(value = "商户贴息费率（单位：百分比）")
    private String feeRate;
	/**
	 * 支付方式选择域 支付方式：20 时必填
	 */
	@ApiModelProperty(value = "账户类型，11=个人账户，12=企业账户")
    private String bankAccountType;
    @ApiModelProperty(value = "卡类型，10=借记账户，20=贷记账户")
    private String bankCardType;
    @ApiModelProperty(value = "银行 ID")
    private String bankID;
    @ApiModelProperty(value = "账户名称")
    private String accountName;
    @ApiModelProperty(value = "账户号码")
    private String accountNumber;
    @ApiModelProperty(value = "个人证件类型")
    private String identificationType;
    @ApiModelProperty(value = "证件号码")
    private String identificationNumber;
    @ApiModelProperty(value = "手机号")
    private String phoneNumber;
    @ApiModelProperty(value = "委托协议号,对公结算卡业务必填")
    private String entrustNo;
    @ApiModelProperty(value = "凭证号,对公结算卡业务必填,传凭证号（token")
    private String tokenNo;
	/**
	 * 聚合支付方式选择域 支付方式：PaymentWay=40 必填
	 */
    @ApiModelProperty(value = "聚合支付类型，10=微信，20=支付宝，30=银联")
    private String qRPaymentType;
    @ApiModelProperty(value = "聚合支付方式，41=正扫，42=反扫，43=公众号，44=小程序，45=H5，46=APP")
    private String qRPaymentWay;
	@ApiModelProperty(value = "支付场景，10=条码支付，20=声波支付，90=刷脸支付")
	private String paymentScene;
    @ApiModelProperty(value = "预下单订单号")
    private String preTxSN;
    @ApiModelProperty(value = "账户类型")
    private String AccountType;
    @ApiModelProperty(value = "反扫支付授权码")
    private String qRPayCode;
    @ApiModelProperty(value = "付款用户 OPENID")
    private String openID;
    @ApiModelProperty(value = "商户 APPID")
    private String merchantAppID;
    @ApiModelProperty(value = "信用卡限制标识")
    private String qRLimitPay;
	@ApiModelProperty(value = "取消支付后的前台跳转页面")
	private String cancelPayRedirectPageURL;
    @ApiModelProperty(value = "页面跳转方式，10=公众号，20=小程序")
    private String qRPageUrlType;
	/**
	 * 跳转支付选择域 PaymentWay=80 必填
	 */
    @ApiModelProperty(value = "跳转前来源")
    private String redirectSource;
    @ApiModelProperty(value = "支付方式")
    private String payWay;
    @ApiModelProperty(value = "支付类型")
    private String payType;
    @ApiModelProperty(value = "发卡行")
    private String redirectPayBankID;
    @ApiModelProperty(value = "支付方式限制")
    private String limitPay;
    @ApiModelProperty(value = "AppID（商户进件录人）")
    private String subAppID;
    @ApiModelProperty(value = "用户 ID")
    private String subOpenID;
    @ApiModelProperty(value = "分期控制标识")
    private String installmentType;
    @ApiModelProperty(value = "手续费收取模式，10-商户全额贴息，11=商户部分贴息，20-持卡人付息")
    private String feeMode;
    @ApiModelProperty(value = "支付类型为33,分期控制标识为20-指定分期必填")
    private String bankAccountNumber;
    @ApiModelProperty(value = "分期期数")
    private String numberOfInstallments;
	/**
	 * 条码支付方式选择域
	 */
	@ApiModelProperty(value = "条码支付类型,10=微信,20=支付宝,30=银联,40=聚合码,50=数字人民币支付")
    private String scanPaymentType;
    @ApiModelProperty(value = "条码支付方式,41=正扫,42=反扫")
    private String scanPaymentWay;
    @ApiModelProperty(value = "反扫支付授权码")
    private String scanPaymentCode;
    @ApiModelProperty(value = "信用卡限制标识")
    private String scanPaymentLimitFlag;
	@ApiModelProperty(value = "成功前台跳转页面,QRPaymentWay=41时填入有效")
	private String redirectPageURL;
    @ApiModelProperty(value = "机具终端 ID")
    private String terminalID;
    @ApiModelProperty(value = "页面跳转方式,10=公众号,20=小程序")
    private String scanPageUrlType;
    @ApiModelProperty(value = "手机号")
    private String o2OPhoneNumber;
    @ApiModelProperty(value = "付款方名称")
    private String o2OPayerName;
	/**
	 * 支付方式：PaymentWay=43 必填
	 */
	@ApiModelProperty(value = "原预授权交易流水号")
    private String authTxSN;
	/**
	 * 支付方式:PaymentWay=02必填
	 */
    @ApiModelProperty(value = "贷款期限")
    private String loanTerm;
    @ApiModelProperty(value = "还款方式：10=一次性还本付息")
    private String repaymentType;
    @ApiModelProperty(value = "用信凭证采集交易流水号")
    private String imageCreditVoucherTxSN;
    @ApiModelProperty(value = "业务品种")
    private String businessCategory;
    @ApiModelProperty(value = "合同起始日期")
    private String contractStartDate;
    @ApiModelProperty(value = "合同终止日期")
    private String contractEndDate;
    @ApiModelProperty(value = "面客年利率")
    private String yearlyInterestRate;
    @ApiModelProperty(value = "分账结算域")
    private ArrayList<SplitItem> splitItemsList;
}
