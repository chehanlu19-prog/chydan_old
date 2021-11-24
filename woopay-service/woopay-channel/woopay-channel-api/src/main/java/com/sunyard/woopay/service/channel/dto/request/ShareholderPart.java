package com.sunyard.woopay.service.channel.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName ShareholderPart
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 16:37
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ShareholderPart {

    private String shareholderName;
    private String shCredentialType;
    private String shCredentialNumber;
    private String shPersonIssDate;
    private String shPersonExpiryDate;
}
