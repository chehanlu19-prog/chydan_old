package com.sunyard.woopay.service.channel.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName RechargeDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 充值请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 10:00
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "充值请求参数")
public class RechargeDto {

    @ApiModelProperty(value = "机构编号")
    private String institutionID;
    @ApiModelProperty(value = "交易流水号")
    private String txSN;
    @ApiModelProperty(value = "用户")
    private String userID;
    @ApiModelProperty(value = "确权方式")
    private String acceptanceConfirmType;
    @ApiModelProperty(value = "支付方式,10=快捷支付,20=网银支付,40=聚合支付,80=跳转支付")
    private String paymentWay;
    @ApiModelProperty(value = "交易金额")
    private String amount;
    @ApiModelProperty(value = "交易失效时间")
    private String expirePeriod;
    @ApiModelProperty(value = "后台通知地址")
    private String noticeURL;
    @ApiModelProperty(value = "回调 URL 地址")
    private String pageURL;
    @ApiModelProperty(value = "商品名称")
    private String goodsName;
    @ApiModelProperty(value = "平台名称")
    private String platformName;
    @ApiModelProperty(value = "用户 IP")
    private String clientIP;
    @ApiModelProperty(value = "备注")
    private String remark;
    /**
     * 快捷支付选择域
     */
    @ApiModelProperty(value = "快捷绑定流水号")
    private String bindingTxSN;
    @ApiModelProperty(value = "验短标识，0-不需要(默认)，1-需要")
    private String sMSVerification;
    /**
     * 网银支付方式选择域
     */
    @ApiModelProperty(value = "银行 ID")
    private String bankID;
    @ApiModelProperty(value = "账户类型：11=个人账户,12=企业账户")
    private String bankAccountType;
    /**
     * 聚合支付方式选择域
     */
    @ApiModelProperty(value = "聚合支付类型,41=正扫,42=反扫,43=公众号,44=小程序,46=APP")
    private String qRPaymentType;
    @ApiModelProperty(value = "聚合支付方式,10=微信,20=支付宝,30=银联")
    private String qRPaymentWay;
    @ApiModelProperty(value = "反扫支付授权码")
    private String qRPayCode;
    @ApiModelProperty(value = "聚合支付场景,10=条码支付,20=声波支付,90=刷脸支付")
    private String paymentScene;
    @ApiModelProperty(value = "预下单订单号")
    private String preTxSN;
    @ApiModelProperty(value = "付款用户 ID")
    private String openID;
    @ApiModelProperty(value = "商户 APPID")
    private String merchantAppID;
    /**
     * 跳转支付选择域 支付方式：PaymentWay=80 必填
     */
    @ApiModelProperty(value = "跳转前来源,10=App,20=H5,30=公众号,40=小程序")
    private String redirectSource;
    @ApiModelProperty(value = "支付方式,45=H5,46=APP,47=手机迷你付,48=手机Pay,50=JSAPI,51=小程序支付")
    private String payWay;
    @ApiModelProperty(value = "支付类型,30=手机网银,31=微信,32=支付宝,33=银联,34=Apple Pay,35=Android Pay")
    private String payType;
    @ApiModelProperty(value = "发卡行，PayType=30 时必填")
    private String redirectPayBankID;
    @ApiModelProperty(value = "AppID（商户进件录入），微信必填，PayType=31支付宝选填（支付宝直连必填）")
    private String subAppID;
    @ApiModelProperty(value = "用户 ID，微信：openid，支付宝：buyer_user_id（PayWay=50/51必填）")
    private String subOpenID;

    //private String bankCardType;
    //private String terminalID;
    //private String userType;
    //private String qRPageUrlType;
}
