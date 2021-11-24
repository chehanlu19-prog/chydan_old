package com.sunyard.woopay.service.channel.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName RechargeOrWithDrawalQueryDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 提现查询请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 10:05
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RechargeOrWithDrawalQueryDto {

    private String institutionID;
    private String sourceTxSN;
    private String sourceTxCode;
}
