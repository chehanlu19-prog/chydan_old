package com.sunyard.woopay.service.account.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 开户流水查询
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@ApiModel(value = "开户流水查询请求DTO")
public class ApplyLogQueryReqDto implements Serializable,Validate {

    @NotNull
    @ApiModelProperty(value="所属源类型")
    private String blngSrcTp;

    @NotNull
    @ApiModelProperty(value="所属源编号")
    private String blngSrcId;

    @NotNull
    @ApiModelProperty(value="通道编号")
    private String galleryId;

    /**
     * 01-影印件采集
     * 02-绑卡申请
     * 03-开户申请
     * 04-签约申请
     * 05-进件申请
     */
    @NotNull
    @ApiModelProperty(value="申请类型")
    private String applyType;

    @Override
    public void validateParam() {
        ParamValidateUtils.validate(this);
    }
}