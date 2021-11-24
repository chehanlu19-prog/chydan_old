package com.sunyard.woopay.service.channel.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import payment.api.vo.AttachInfo;

import java.util.ArrayList;

/**
 * @ClassName MerchantIntoPieceDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 商户进件请求实体类
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 10:33
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MerchantIntoPieceDto {

    private String institutionID;
    private String applyNo;
    private String userID;
    private String bindingTxSN;
    private String payWay;
    private String category;
    private String servicePhone;
    private String platformName;
    private String extension;
    private ArrayList<AttachInfo> attachInfoList;
}
