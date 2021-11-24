package com.sunyard.woopay.service.channel.dto.request;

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
public class ImageInfo {

    private String imageInfo;
    private String imageType;
    private String imageContent;
}
