package com.sunyard.woopay.service.channel.cpcn.dto.openAccount4601;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @ClassName ShareholderPart
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.openAccount4601
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/21 14:09
 * @Version: V1.0
 */
@Data
public class ShareholderPart {

    @XStreamAlias("ShareholderName")
    private String shareholderName;
    @XStreamAlias("ShCredentialType")
    private String shCredentialType;
    @XStreamAlias("ShCredentialNumber")
    private String shCredentialNumber;
    @XStreamAlias("ShPersonIssDate")
    private String shPersonIssDate;
    @XStreamAlias("ShPersonExpiryDate")
    private String shPersonExpiryDate;
}
