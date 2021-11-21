package com.sunyard.woopay.service.channel.cpcn.dto.cardBind4611;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @ClassName CardBindReqBody
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.cardBind4611
 * @Description: 绑卡请求参数实体
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/21 15:18
 * @Version: V1.0
 */
@Data
public class CardBindReqBody {

    @XStreamAlias("InstitutionID")
    private String institutionID;
    @XStreamAlias("BindingTxSN")
    private String bindingTxSN;
    @XStreamAlias("UserID")
    private String userID;
    @XStreamAlias("PayeeUserID")
    private String payeeUserID;
    @XStreamAlias("AcceptanceConfirmType")
    private String acceptanceConfirmType;
    @XStreamAlias("BankCardType")
    private String bankCardType;
    @XStreamAlias("OperationFlag")
    private String operationFlag;
    @XStreamAlias("UpgradeTxSN")
    private String upgradeTxSN;
    @XStreamAlias("BindingWay")
    private String bindingWay;
    @XStreamAlias("CredentialType")
    private String credentialType;
    @XStreamAlias("CredentialNumber")
    private String credentialNumber;
    @XStreamAlias("BankID")
    private String bankID;
    @XStreamAlias("BankAccountType")
    private String bankAccountType;
    @XStreamAlias("BankAccountName")
    private String bankAccountName;
    @XStreamAlias("BankAccountNumber")
    private String bankAccountNumber;
    @XStreamAlias("BankPhoneNumber")
    private String bankPhoneNumber;
    @XStreamAlias("BranchName")
    private String branchName;
    @XStreamAlias("CNAPSCode")
    private String cNAPSCode;
    @XStreamAlias("Province")
    private String province;
    @XStreamAlias("City")
    private String city;
    @XStreamAlias("ValidDate")
    private String validDate;
    @XStreamAlias("CVN2")
    private String cVN2;
    @XStreamAlias("TransferChargeFlag")
    private String transferChargeFlag;
    @XStreamAlias("NoticeURL")
    private String noticeURL;
    @XStreamAlias("PageURL")
    private String pageURL;
}
