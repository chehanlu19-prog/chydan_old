package com.sunyard.woopay.service.channel.dto.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName PayApiResDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.response
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/25 14:36
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "交易API响应参数")
public class PayApiResDto {

    @ApiModelProperty(value = "机构编号")
    private String institutionID;
    @ApiModelProperty(value = "统一订单号")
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
     *
     */
    @ApiModelProperty(value = "支付状态")
    private String status;
    @ApiModelProperty(value = "用信申请 URL")
    private String creditPayURL;
    @ApiModelProperty(value = "收款用户手续费总金额,单位:分")
    private String payeeUserFee;
    @ApiModelProperty(value = "付款人手续费总金额,单位:分")
    private String payerUserFee;
    @ApiModelProperty(value = "支付 URL")
    private String eBankPayURL;
    @ApiModelProperty(value = "支付宝微信聚合码二维码")
    private String qRCodeURL;
    @ApiModelProperty(value = "支付宝微信聚合码二维码图片 URL")
    private String qRImageURL;
    @ApiModelProperty(value = "授权码")
    private String qRAuthCode;
    @ApiModelProperty(value = "付款用户 ID")
    private String payerID;
    /**
     * 实际支付方式为微信，支付时为微信
     * 的子商户 appid下用户唯一标识
     */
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
    @ApiModelProperty(value = "支付回单流水号")
    private String bankTraceNo;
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

    private String expireTime;
    private String traceNo;
}
