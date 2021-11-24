package com.sunyard.woopay.service.channel.dto.request;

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
public class AttachInfo {

    private String payType;
    private String appID;
    private String authPath;
}
