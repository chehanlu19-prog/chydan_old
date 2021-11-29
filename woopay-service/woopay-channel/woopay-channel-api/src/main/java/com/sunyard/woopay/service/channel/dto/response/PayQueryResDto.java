package com.sunyard.woopay.service.channel.dto.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName PayQueryResDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.response
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/25 15:03
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "支付查询响应参数")
public class PayQueryResDto {

    @ApiModelProperty(value = "机构编号")
    private String institutionID;
    @ApiModelProperty(value = "订单号")
    private String orderNo;
    @ApiModelProperty(value = "支付流水号")
    private String txSN;
    @ApiModelProperty(value = "支付金额，单位：分")
    private String amount;
    @ApiModelProperty(value = "可用分账金额，单位：分")
    private String availableSplitAmount;
    /**
     * 支付状态:
     * 10=未支付
     * 20=支付处理中
     * 30=支付成功
     * 40=支付失败
     * 50=订单关闭
     */
    @ApiModelProperty(value = "支付状态")
    private String status;
    /**
     * 支付方式:
     * 00=余额支付,02=信用支付,10=快捷支付
     * 11=信用卡分期(快捷),20=网银支付,30=代收支付
     * 40=聚合支付(停止接入新商户),42=条码支付
     * 43-扫码预授权,50=O2O,0=POS（暂不支,持）
     * 80=跳转支付,81=信用卡分期(银联 H5),90=外卡收单
     */
    @ApiModelProperty(value = "支付方式")
    private String paymentWay;
    @ApiModelProperty(value = "收款用户手续费总金额,单位:分")
    private String payeeUserFee;
    @ApiModelProperty(value = "付款人手续费总金额,单位:分")
    private String payerUserFee;
    @ApiModelProperty(value = "聚合支付类型,10=微信,20=支付宝,30=银联,40=聚合码")
    private String qRPaymentType;
    /**
     * 聚合支付方式:
     * 41=正扫,42=反扫
     * 43=公众号（服务窗）
     * 44=小程序,45=H5,46=APP
     */
    @ApiModelProperty(value = "聚合支付方式")
    private String qRPaymentWay;
    @ApiModelProperty(value = "实际支付方式,10=微信,20=支付宝,30=银联")
    private String actualPayType;
    @ApiModelProperty(value = "申码系统流水号")
    private String applyCodeNO;
    @ApiModelProperty(value = "付款银行")
    private String bankID;
    @ApiModelProperty(value = "付款账户名称")
    private String payerAccountName;
    @ApiModelProperty(value = "付款账户号码")
    private String payerAccountNumber;
    @ApiModelProperty(value = "分支行")
    private String payerBranchName;
    @ApiModelProperty(value = "省")
    private String payerProvince;
    @ApiModelProperty(value = "城市")
    private String payerCity;
    @ApiModelProperty(value = "支付回单流水号")
    private String bankTraceNo;
    @ApiModelProperty(value = "分期银行")
    private String installmentBankID;
    @ApiModelProperty(value = "分期期数")
    private String installmentPeriods;
    @ApiModelProperty(value = "失效时间")
    private String expireTime;
    @ApiModelProperty(value = "付款用户 ID")
    private String payerID;
    @ApiModelProperty(value = "支付类型:21-B2C,22-B2B")
    private String orderType;
    @ApiModelProperty(value = "收款人用户 ID")
    private String payeeUserID;
    @ApiModelProperty(value = "收款人账号")
    private String payeeAccountNumber;
    @ApiModelProperty(value = "实际支付方式为微信，支付时为微信的子商户appid 下用户唯一标识")
    private String subOpenID;
    /**
     * 实际支付银行卡类型：
     * 10=余额
     * 20=借记卡
     * 30=贷记卡
     * 40=其他
     */
    @ApiModelProperty(value = "实际支付银行卡类型")
    private String actualCardType;
    @ApiModelProperty(value = "转账识别码")
    private String udID;
    @ApiModelProperty(value = "用信申请 URL")
    private String creditPayURL;
    @ApiModelProperty(value = "付款人实际支付金额，单位：分")
    private String payAmount;
    @ApiModelProperty(value = "支付结果补充域（json 字符串）")
    private String supplementRegion;
    @ApiModelProperty(value = "支付成功时间")
    private String responseTime;
    @ApiModelProperty(value = "响应代码")
    private String responseCode;
    @ApiModelProperty(value = "响应消息")
    private String responseMessage;
}
