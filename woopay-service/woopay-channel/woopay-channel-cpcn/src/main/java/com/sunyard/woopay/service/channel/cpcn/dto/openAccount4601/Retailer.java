package com.sunyard.woopay.service.channel.cpcn.dto.openAccount4601;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @ClassName Retailer
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.openAccount4601
 * @Description: TODO
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/21 14:49
 * @Version: V1.0
 */
@Data
public class Retailer {

    @XStreamAlias("ManagerName")
    private String managerName;
    @XStreamAlias("ManagerCredentialType")
    private String managerCredentialType;
    @XStreamAlias("ManagerCredentialNumber")
    private String managerCredentialNumber;
    @XStreamAlias("ManagerIssDate")
    private String managerIssDate;
    @XStreamAlias("ManagerExpiryDate")
    private String managerExpiryDate;
    @XStreamAlias("ManagerContactNumber")
    private String managerContactNumber;
    @XStreamAlias("ManagerEmail")
    private String managerEmail;
    @XStreamAlias("ManagerCredentialAddress")
    private String managerCredentialAddress;
    @XStreamAlias("ManagerOccupation")
    private String managerOccupation;
    @XStreamAlias("RetailerRegNumber")
    private String retailerRegNumber;
    @XStreamAlias("RetailerName")
    private String retailerName;
    @XStreamAlias("RetailerLicenseIssDate")
    private String retailerLicenseIssDate;
    @XStreamAlias("RetailerLicenseExpiryDate")
    private String retailerLicenseExpiryDate;
    @XStreamAlias("RetailerFormation")
    private String retailerFormation;
    @XStreamAlias("RetailerAddress")
    private String retailerAddress;
    @XStreamAlias("RetailerProvince")
    private String retailerProvince;
    @XStreamAlias("RetailerCity")
    private String retailerCity;
    @XStreamAlias("RetailerDistrict")
    private String retailerDistrict;
    @XStreamAlias("RetailerBusinessScope")
    private String retailerBusinessScope;
}
