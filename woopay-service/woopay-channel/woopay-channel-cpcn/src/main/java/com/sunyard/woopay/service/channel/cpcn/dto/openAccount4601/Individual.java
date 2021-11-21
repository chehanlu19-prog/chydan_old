package com.sunyard.woopay.service.channel.cpcn.dto.openAccount4601;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @ClassName Individual
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.openAccount4601
 * @Description: TODO
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/21 14:44
 * @Version: V1.0
 */
@Data
public class Individual {

    @XStreamAlias("PhoneNumber")
    private String phoneNumber;
    @XStreamAlias("UserName")
    private String userName;
    @XStreamAlias("CredentialType")
    private String credentialType;
    @XStreamAlias("CredentialNumber")
    private String credentialNumber;
    @XStreamAlias("IssDate")
    private String issDate;
    @XStreamAlias("ExpiryDate")
    private String expiryDate;
    @XStreamAlias("IndAddress")
    private String indAddress;
    @XStreamAlias("IndEmail")
    private String indEmail;
    @XStreamAlias("CredentialAddress")
    private String credentialAddress;
    @XStreamAlias("Occupation")
    private String occupation;
}
