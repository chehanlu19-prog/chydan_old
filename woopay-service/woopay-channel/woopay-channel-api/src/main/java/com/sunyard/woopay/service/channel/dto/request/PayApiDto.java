package com.sunyard.woopay.service.channel.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import payment.api.vo.SplitItem;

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
public class PayApiDto {

    private String institutionID;
    private String txSN;
    private String orderNo;
    private String terminalUserID;
    private String payerUserID;
    private String payeeUserID;
    private String payeeAccountNumber;
    private String paymentWay;
    private String amount;
    private String expirePeriod;
    private String pageURL;
    private String goodsTag;
    private String goodsName;
    private String platformName;
    private String clientIP;
    private String hasSubsequentSplit;
    private String noticeURL;
    private String remark;
    private String deductionSettlementFlag;
    private String extension;
    private String sMSVerification;
    private String bindingTxSN;
    private String installmentPeriods;
    private String interestType;
    private String cVN2;
    private String validateDate;
    private String feeRate;
    private String bankAccountType;
    private String bankCardType;
    private String bankID;
    private String accountName;
    private String accountNumber;
    private String identificationType;
    private String identificationNumber;
    private String phoneNumber;
    private String entrustNo;
    private String tokenNo;
    private String qRPaymentType;
    private String qRPaymentWay;
    private String preTxSN;
    private String accountType;
    private String paymentScene;
    private String qRPayCode;
    private String openID;
    private String merchantAppID;
    private String qRLimitPay;
    private String qRPageUrlType;
    private String redirectSource;
    private String payWay;
    private String payType;
    private String redirectPayBankID;
    private String limitPay;
    private String subAppID;
    private String subOpenID;
    private String installmentType;
    private String feeMode;
    private String bankAccountNumber;
    private String numberOfInstallments;
    private String scanPaymentType;
    private String scanPaymentWay;
    private String scanPaymentCode;
    private String scanPaymentLimitFlag;
    private String cancelPayRedirectPageURL;
    private String terminalID;
    private String scanPageUrlType;
    private String redirectPageURL;
    private String o2OPhoneNumber;
    private String o2OPayerName;
    private String authTxSN;
    private String loanTerm;
    private String repaymentType;
    private String imageCreditVoucherTxSN;
    private String paymentType;
    private String businessCategory;
    private String contractStartDate;
    private String contractEndDate;
    private String yearlyInterestRate;
    private ArrayList<SplitItem> splitItemsList;
}
