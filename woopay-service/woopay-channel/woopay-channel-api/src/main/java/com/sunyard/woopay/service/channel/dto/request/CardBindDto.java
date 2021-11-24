package com.sunyard.woopay.service.channel.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName CardBindDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 绑卡请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 9:32
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CardBindDto {
    private String institutionID;
    private String bindingTxSN;
    private String userID;
    private String payeeUserID;
    private String acceptanceConfirmType;
    private String bankCardType;
    private String operationFlag;
    private String upgradeTxSN;
    private String bindingWay;
    private String credentialType;
    private String credentialNumber;
    private String bankID;
    private String bankAccountType;
    private String bankAccountName;
    private String bankAccountNumber;
    private String bankPhoneNumber;
    private String branchName;
    private String cNAPSCode;
    private String province;
    private String city;
    private String validDate;
    private String cVN2;
    private String transferChargeFlag;
    private String noticeURL;
    private String pageURL;
}
