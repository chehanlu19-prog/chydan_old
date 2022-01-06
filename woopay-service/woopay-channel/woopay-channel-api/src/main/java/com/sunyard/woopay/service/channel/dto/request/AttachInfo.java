package com.sunyard.woopay.service.channel.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName AttachInfo
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 16:36
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "商户进件请求实体类")
public class AttachInfo {

    @ApiModelProperty(value = "支付类别")
    private String payType;
    @ApiModelProperty(value = "当使用 JSAPI、小程序时此字段必填")
    private String appID;
    @ApiModelProperty(value = "当开通微信公众号支付时此字段必填,最多可填写5个路径，不同的路径使用英文逗号分隔")
    private String authPath;
}
