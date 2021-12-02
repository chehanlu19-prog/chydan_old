package com.sunyard.woopay.service.account.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 影印件采集
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data

@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "影印件采集响应DTO")
public class ImageFileCollectRespDto {

    /**
     * 采集结果
     */
    @ApiModelProperty(value = "采集结果, S-成功 F-失败")
    private String result;

    /**
     * 采集结果描述
     */
    @ApiModelProperty(value = "采集结果描述")
    private String resultMsg;

    /**
     * 文件流水号
     */
    @ApiModelProperty(value = "文件流水号")
    private String imagefileTxSn;
}