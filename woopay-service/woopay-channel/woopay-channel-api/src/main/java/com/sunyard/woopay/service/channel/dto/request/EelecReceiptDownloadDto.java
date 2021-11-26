package com.sunyard.woopay.service.channel.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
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
@ApiModel(value = "电子回单下载请求参数")
public class EelecReceiptDownloadDto {

    @ApiModelProperty(value = "交易流水号")
    private String txSN;
    @ApiModelProperty(value = "机构编号")
    private String institutionID;
    @ApiModelProperty(value = "业务类型，10=充值，20=提现，30=转账，40=支付，41=分账，42=代付")
    private String businessType;
    @ApiModelProperty(value = "业务交易流水号")
    private String sourceTxSN;
    @ApiModelProperty(value = "分账流水号")
    private String sourceSplitTxSN;
}
