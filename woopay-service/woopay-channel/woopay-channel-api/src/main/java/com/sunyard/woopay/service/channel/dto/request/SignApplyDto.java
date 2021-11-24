package com.sunyard.woopay.service.channel.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName SignApplyDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 用户签约申请请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 10:20
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SignApplyDto {

    private String institutionID;
    private String applyNo;
    private String userID;
    private String protocolNumber;
    private String protocolSignerType;
    private String agentPhoneNumber;
    private String agentName;
    private String agentIDNumber;
    private String protocolSignPhoneNumber;
    private String immediatelySign;
    private String noticeURL;
    private String operationType;
    private String bindingTxSN;
    private String bankID;
    private String bankAccountName;
    private String bankAccountNumber;
    private String cNAPSCode;
    private String branchName;
    private String province;
    private String city;
}
