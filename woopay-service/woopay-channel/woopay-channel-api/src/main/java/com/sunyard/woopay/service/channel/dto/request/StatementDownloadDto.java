package com.sunyard.woopay.service.channel.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName StatementDownloadDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 对账单下载请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 11:22
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class StatementDownloadDto {

    private String institutionID;
    private String billDate;
    private String batchNO;
    private String payeeUserID;
}
