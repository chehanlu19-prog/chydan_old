package com.sunyard.woopay.service.channel.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName DelayAccountQueryDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 延迟分账查询请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 11:18
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DelayAccountQueryDto {

    private String institutionID;
    private String txSN;
    private String sourceTxCode;
    private String sourceTxTime;
}
