package com.sunyard.woopay.service.account.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 进件申请
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@ApiModel(value = "进件申请响应DTO")
public class UserIncomeApplyRespDto {

    @ApiModelProperty(value="所属源类型")
    private String blngSrcTp;

    @ApiModelProperty(value="所属源编号")
    private String blngSrcId;

    @ApiModelProperty(value="通道编号")
    private String galleryId;

    @ApiModelProperty(value="账户类型：00-企业 01-个体")
    private String acctType;

    @ApiModelProperty(value = "签约申请结果, S-受理成功 F-受理失败")
    private String result;

    @ApiModelProperty(value = "签约申请结果描述")
    private String resultMsg;
}
