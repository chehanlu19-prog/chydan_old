package com.sunyard.woopay.service.channel.cpcn.dto.openAccount4601;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

import java.util.ArrayList;

/**
 * @ClassName Corporation
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.openAccount4601
 * @Description: TODO
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/21 14:47
 * @Version: V1.0
 */
@Data
public class Corporation {

    @XStreamAlias("CorporationName")
    private String corporationName;
    @XStreamAlias("CorporationShort")
    private String corporationShort;
    @XStreamAlias("CategoryType")
    private String categoryType;
    @XStreamAlias("CorEmail")
    private String corEmail;
    @XStreamAlias("CorAddress")
    private String corAddress;
    @XStreamAlias("Province")
    private String province;
    @XStreamAlias("City")
    private String city;
    @XStreamAlias("District")
    private String district;
    @XStreamAlias("IndustryBelongType")
    private String industryBelongType;
    @XStreamAlias("Industry")
    private String industry;
    @XStreamAlias("Scale")
    private String scale;
    @XStreamAlias("BasicAcctNo")
    private String basicAcctNo;
    @XStreamAlias("ApprovalNo")
    private String approvalNo;
    @XStreamAlias("AuthCapital")
    private String authCapital;
    @XStreamAlias("BusinessScope")
    private String businessScope;
    @XStreamAlias("CorType")
    private String corType;
    @XStreamAlias("UnifiedSocialCreditCode")
    private String unifiedSocialCreditCode;
    @XStreamAlias("AllLicenceIssDate")
    private String allLicenceIssDate;
    @XStreamAlias("AllLicenceExpiryDate")
    private String allLicenceExpiryDate;
    @XStreamAlias("LegalPersonName")
    private String legalPersonName;
    @XStreamAlias("LegalCredentialType")
    private String legalCredentialType;
    @XStreamAlias("LegalCredentialNumber")
    private String legalCredentialNumber;
    @XStreamAlias("LegalPersonIssDate")
    private String legalPersonIssDate;
    @XStreamAlias("LegalPersonExpiryDate")
    private String legalPersonExpiryDate;
    @XStreamAlias("LegalPersonContactNumber")
    private String legalPersonContactNumber;
    @XStreamAlias("LegalPersonEmail")
    private String legalPersonEmail;
    @XStreamAlias("Shareholder")
    private String shareholder;
    @XStreamAlias("Controller")
    private String controller;
    @XStreamAlias("ConsigneeName")
    private String consigneeName;
    @XStreamAlias("ConsigneeCredentialType")
    private String consigneeCredentialType;
    @XStreamAlias("ConsigneeCredentialNumber")
    private String consigneeCredentialNumber;
    @XStreamAlias("ConsigneeIssDate")
    private String consigneeIssDate;
    @XStreamAlias("ConsigneeExpiryDate")
    private String consigneeExpiryDate;
    @XStreamAlias("ConsigneeContactNumber")
    private String consigneeContactNumber;
    @XStreamAlias("Beneficiary")
    private String beneficiary;
    @XStreamAlias("ShareholderPart")
    private ArrayList<ShareholderPart> shareholderPartsList;
}
