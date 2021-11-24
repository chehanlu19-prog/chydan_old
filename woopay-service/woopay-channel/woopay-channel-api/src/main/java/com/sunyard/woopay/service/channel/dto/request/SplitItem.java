package com.sunyard.woopay.service.channel.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName SplitItem
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 16:34
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SplitItem {

    private String splitTxSN;
    private String splitUserID;
    private String splitAccountNumber;
    private String splitBindingTxSN;
    private String splitBankAccountType;
    private String splitBankID;
    private String splitBankAccountName;
    private String splitBankAccountNumber;
    private String splitAmount;
    private String splitFrozenAmount;
    private String note;
    private String splitBusinessType;
    private String percentage;
    private String splitAccountType;
    private String sourceSplitTxSN;
    private String sourceSplitAmount;
    private String status;
    private String responseTime;
    private String responseCode;
    private String responseMessage;
    private String splitPaymentTxSN;
    private String txSN;
    private String splitResponseTime;
    private String receiptContent;
    private String cNAPSCode;
    private String unfrozenTxSN;
    private String unfrozenAmount;
    private String splitPayFee;
    private String splitFee;
}
