package com.sunyard.woopay.service.channel.dto.request;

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
public class RechargeDto {

    private String institutionID;
    private String txSN;
    private String userID;
    private String userType;
    private String acceptanceConfirmType;
    private String paymentWay;
    private String amount;
    private String expirePeriod;
    private String noticeURL;
    private String pageURL;
    private String goodsName;
    private String platformName;
    private String clientIP;
    private String remark;
    private String bindingTxSN;
    private String sMSVerification;
    private String bankID;
    private String bankAccountType;
    private String qRPaymentType;
    private String qRPaymentWay;
    private String qRPageUrlType;
    private String qRPayCode;
    private String paymentScene;
    private String preTxSN;
    private String openID;
    private String merchantAppID;
    private String terminalID;
    private String redirectSource;
    private String payWay;
    private String payType;
    private String redirectPayBankID;
    private String subAppID;
    private String subOpenID;
    private String bankCardType;
}
