package com.sunyard.woopay.service.channel.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName ImageInfo
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 16:40
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "影印件采集请求参数")
public class ImageInfo {

    @ApiModelProperty(value = "影印件明细")
    private String imageInfo;
    @ApiModelProperty(value = "影印件类别：")
    private String imageType;
    @ApiModelProperty(value = "影印件大小不超过1.8MB，图片二进制数据转BASE64编码")
    private String imageContent;
}
