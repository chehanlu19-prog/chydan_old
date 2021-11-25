package com.sunyard.woopay.service.channel.dto.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName MerchantIntoPieceResDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.response
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/25 15:57
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "商户进件请响应体类")
public class MerchantIntoPieceResDto {

    @ApiModelProperty(value = "进件状态：20 - 受理成功 50 - 失败")
    private String status;
    @ApiModelProperty(value = "响应代码")
    private String responseCode;
    @ApiModelProperty(value = "响应消息")
    private String responseMessage;
    @ApiModelProperty(value = "响应时间 格式：yyyyMMddhh24mmss")
    private String responseTime;
}
