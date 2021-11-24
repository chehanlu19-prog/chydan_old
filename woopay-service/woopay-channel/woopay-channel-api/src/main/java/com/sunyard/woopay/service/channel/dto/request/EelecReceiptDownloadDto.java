package com.sunyard.woopay.service.channel.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName EelecReceiptDownloadDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 电子回单下载请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 10:51
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EelecReceiptDownloadDto {
    private String txSN;
    private String institutionID;
    private String businessType;
    private String sourceTxSN;
    private String sourceSplitTxSN;
}
