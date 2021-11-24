package com.sunyard.woopay.service.channel.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import payment.api.vo.ImageInfo;

import java.util.ArrayList;

/**
 * @ClassName PhotoCopyCollectDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 影印件采集请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 9:20
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PhotoCopyCollectDto {

    private String institutionID;
    private String txSN;
    private String businessType;
    private String userType;
    private String userID;
    private ArrayList<ImageInfo> imageInfoList;
}
