package com.sunyard.woopay.service.account.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 开户流水查询
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@ApiModel(value = "开户流水查询响应DTO")
public class ApplyLogQueryRespDto {

    @ApiModelProperty(value="所属源类型")
    private String blngSrcTp;

    @ApiModelProperty(value="所属源编号")
    private String blngSrcId;

    @ApiModelProperty(value="所属源名称")
    private String blngSrcName;

    @ApiModelProperty(value="通道编号")
    private String galleryId;

    @ApiModelProperty(value="申请类型")
    private String applyType;

    @ApiModelProperty(value="申请数据")
    private String applyData;

    @ApiModelProperty(value="申请结果描述")
    private String applyMsg;

    @ApiModelProperty(value="通知结果描述")
    private String notifyMsg;

    @ApiModelProperty(value="申请状态")
    private String applyStatus;
}
