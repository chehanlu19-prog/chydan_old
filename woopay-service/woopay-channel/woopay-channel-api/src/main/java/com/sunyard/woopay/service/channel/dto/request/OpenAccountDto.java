package com.sunyard.woopay.service.channel.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import payment.api.vo.ShareholderPart;

import java.util.ArrayList;

/**
 * @ClassName OpenAccountDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 开户请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 9:40
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OpenAccountDto {

    private String institutionID;
    private String txSN;
    private String userID;
    private String parentUserID;
    private String userType;
    private String acceptanceConfirmType;
    private String accountLevel;
    private String imageCollectionTxSN;
    private String noticeURL;
    private String businessType;
    private String phoneNumber;
    private String userName;
    private String credentialType;
    private String credentialNumber;
    private String issDate;
    private String expiryDate;
    private String indAddress;
    private String indEmail;
    private String credentialAddress;
    private String occupation;
    private String corporationName;
    private String corporationShort;
    private String categoryType;
    private String corEmail;
    private String corAddress;
    private String province;
    private String city;
    private String district;
    private String industryBelongType;
    private String industry;
    private String scale;
    private String basicAcctNo;
    private String approvalNo;
    private String authCapital;
    private String businessScope;
    private String corType;
    private String unifiedSocialCreditCode;
    private String allLicenceIssDate;
    private String allLicenceExpiryDate;
    private String legalPersonName;
    private String legalCredentialType;
    private String legalCredentialNumber;
    private String legalPersonIssDate;
    private String legalPersonExpiryDate;
    private String legalPersonContactNumber;
    private String legalPersonEmail;
    private String shareholder;
    private String controller;
    private String beneficiary;
    private String consigneeName;
    private String consigneeCredentialType;
    private String consigneeCredentialNumber;
    private String consigneeIssDate;
    private String consigneeExpiryDate;
    private String consigneeContactNumber;
    private ArrayList<ShareholderPart> shareholderPartsList;
    private String managerName;
    private String managerCredentialType;
    private String managerCredentialNumber;
    private String managerIssDate;
    private String managerExpiryDate;
    private String managerContactNumber;
    private String managerEmail;
    private String managerCredentialAddress;
    private String managerOccupation;
    private String retailerRegNumber;
    private String retailerName;
    private String retailerLicenseIssDate;
    private String retailerLicenseExpiryDate;
    private String retailerFormation;
    private String retailerAddress;
    private String retailerProvince;
    private String retailerCity;
    private String retailerDistrict;
    private String retailerBusinessScope;
    private String bindingTxSN;
    private String bankID;
    private String bankAccountNumber;
    private String bankPhoneNumber;
    private String cNAPSCode;
    private String branchName;
    private String bankProvince;
    private String bankCity;
}
