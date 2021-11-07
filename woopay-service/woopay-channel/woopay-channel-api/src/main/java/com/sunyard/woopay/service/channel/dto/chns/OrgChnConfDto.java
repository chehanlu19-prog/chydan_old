package com.sunyard.woopay.service.channel.dto.chns;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrgChnConfDto {

    private String orgId;
    private String gateChnId;
    private String chnMchId;
    private String appId;
    private String ourPriKey;
    private String chnPubKey;
    private String certKey;
    private String certPath;
    private String merId;
    private String wxAppId;
    private String wxMchId;
    private String aliAppId;
    private String aliAuthCode;
    private String sysProviderId;
    private String costRate;
    private String description;
    private String status;
    private String signType;

}