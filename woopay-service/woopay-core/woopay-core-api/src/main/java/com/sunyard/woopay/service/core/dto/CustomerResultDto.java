package com.sunyard.woopay.service.core.dto;

import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @description: 客户信息结果Dto
 * @author: jiaB.Jin
 * @create: 2021-11-22 15:07
 **/
@Data
@ApiModel(value = "客户信息结果Dto")
public class CustomerResultDto extends ApiRespContentDto implements Serializable {

    @ApiModelProperty(value = "客户名称")
    private String customerName;

    @ApiModelProperty(value = "手机号码")
    private String phoneNumber;

    @ApiModelProperty(value = "人脸识别结果(未通过-01 已通过-00)")
    private String faceRecognition;

    @ApiModelProperty(value = "实名状态(未实名-01 已实名-00)")
    private String realNameStatus;
}
