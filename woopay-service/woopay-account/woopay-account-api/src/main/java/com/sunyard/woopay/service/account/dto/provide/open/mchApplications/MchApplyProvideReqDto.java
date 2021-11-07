package com.sunyard.woopay.service.account.dto.provide.open.mchApplications;

import com.sunyard.woopay.service.account.dto.detail.info.*;
import com.sunyard.woopay.service.account.dto.provide.BaseReqDto;
import lombok.Getter;
import lombok.Setter;

import java.util.Arrays;

/**
 * 二级商户进件请求
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Getter
@Setter
public class MchApplyProvideReqDto extends BaseReqDto {

    private String applyId;
    private String organizationType;
    private String shortName;
    private BusinessLicenseInfo businessLicense;
    private OrganizationCertInfo organizationCert;
    private TaxRegistrationCertInfo taxRegistrationCert;
    private SettleAcctInfo settleAcct;
    private LegalPersonIdCardInfo legalPersonIdCard;
    private ContactIdCardInfo contactIdCard;

    private String legalPersonMobileNumber;
    private String contactMobileNumber;
    private String contactEmail;
    private BusinessInfo businessInfo;
    private HoldingCompanyInfo holdingCompany;

    private Arrays additionImgs;
    private String additionDesc;
    private String password;
    private String metadata;
}
