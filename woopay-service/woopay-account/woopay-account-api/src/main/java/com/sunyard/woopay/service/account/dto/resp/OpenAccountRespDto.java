package com.sunyard.woopay.service.account.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 开户申请
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@ApiModel(value = "开户申请响应DTO")
public class OpenAccountRespDto {

    @ApiModelProperty(value="请求申请编号")
    private String reqApplyId;

    @ApiModelProperty(value="返回申请编号")
    private String applyId;

    @ApiModelProperty(value = "开户申请结果, S-成功 F-失败")
    private String result;

    @ApiModelProperty(value = "开户申请结果描述")
    private String resultMsg;
}
