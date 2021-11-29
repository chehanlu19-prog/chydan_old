package com.sunyard.woopay.service.channel.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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
@ApiModel(value = "影印件采集请求参数")
public class PhotoCopyCollectDto {

    @ApiModelProperty(value = "机构编号")
    private String institutionID;
    @ApiModelProperty(value = "交易流水号")
    private String txSN;
    /**
     * 业务类型：
     * 10-壹企付-开户上传身份影印图片（默认）
     * 11-壹企付-实名用户补充影印件
     * 20-薪享付-签约上传身份影印图片
     * 30-信用支付-准入授权影像件
     * 40-信用支付-用信申请凭证
     *
     */
    @ApiModelProperty(value = "业务类型：")
    private String businessType;
    @ApiModelProperty(value = "用户类型,11=个人,12=企业,13=个体户")
    private String userType;
    @ApiModelProperty(value = "用户ID，实名用户补充影印件时，必填；仅支持实名用户补充影印件")
    private String userID;
    @ApiModelProperty(value = "影印件明细")
    private ArrayList<ImageInfo> imageInfoList;
}
