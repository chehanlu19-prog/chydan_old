package com.sunyard.woopay.service.channel.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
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
@ApiModel(value = "对账单下载请求参数")
public class StatementDownloadDto {

    @ApiModelProperty(value = "机构编号")
    private String institutionID;
    @ApiModelProperty(value = "对账日期 格式：YYYYMMDD")
    private String billDate;
    @ApiModelProperty(value = "收款用户 ID")
    private String batchNO;
    @ApiModelProperty(value = "01-24,批次号可以不填,为空时下载该天的对账文件如:20191213.zip")
    private String payeeUserID;
}
