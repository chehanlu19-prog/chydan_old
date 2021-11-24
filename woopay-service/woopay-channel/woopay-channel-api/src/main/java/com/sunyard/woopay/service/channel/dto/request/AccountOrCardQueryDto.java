package com.sunyard.woopay.service.channel.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName AccountOrCardQueryDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 开户/绑卡查询请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 9:57
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccountOrCardQueryDto {

    private String institutionID;
    private String sourceTxSN;
    private String sourceTxCode;
    private String operationFlag;
    private String userType;
}
