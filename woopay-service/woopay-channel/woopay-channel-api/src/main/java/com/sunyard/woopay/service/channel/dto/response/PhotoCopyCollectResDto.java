package com.sunyard.woopay.service.channel.dto.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName PhotoCopyCollectResDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.response
 * @Description: 影印件采集返回参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/25 13:41
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "影印件采集请求参数")
public class PhotoCopyCollectResDto {

    @ApiModelProperty(value = "交易流水号")
    private String txSN;
    @ApiModelProperty(value = "交易状态：20=采集成功，30=采集失败")
    private String status;
    @ApiModelProperty(value = "响应代码，Status=30 时必填")
    private String responseCode;
    @ApiModelProperty(value = "响应消息，Status=30 时必填")
    private String responseMessage;
}
