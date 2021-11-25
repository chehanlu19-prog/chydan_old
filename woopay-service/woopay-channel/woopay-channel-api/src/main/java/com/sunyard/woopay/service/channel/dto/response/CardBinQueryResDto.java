package com.sunyard.woopay.service.channel.dto.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName CardBinQueryResDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.response
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/25 16:05
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "卡bin查询响应参数")
public class CardBinQueryResDto {

    @ApiModelProperty(value = "机构编号")
    private String institutionID;
    @ApiModelProperty(value = "交易流水")
    private String txSN;
    @ApiModelProperty(value = "查询结果：10=未知 20=查询成功")
    private String status;
    @ApiModelProperty(value = "卡介质类型：10=借记卡 20=贷记卡")
    private String cardMediaType;
    @ApiModelProperty(value = "发卡银行 ID")
    private String bankID;
    @ApiModelProperty(value = "发卡银行名称")
    private String bankName;
    @ApiModelProperty(value = "响应代码")
    private String responseCode;
    @ApiModelProperty(value = "响应消息")
    private String responseMessage;
}
