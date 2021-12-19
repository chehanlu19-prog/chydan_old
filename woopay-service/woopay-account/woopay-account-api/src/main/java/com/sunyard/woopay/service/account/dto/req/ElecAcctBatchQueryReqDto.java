package com.sunyard.woopay.service.account.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 电子账户批量查询
 * @author daoq.c
 * @date 2021-12-01 14:41:04
 */
@Data
@ApiModel(value = "电子账户批量查询请求DTO")
public class ElecAcctBatchQueryReqDto implements Serializable,Validate {

    @NotNull
    @ApiModelProperty(value="所属源类型")
    private String blngSrcTp;

    @NotNull
    @ApiModelProperty(value="所属源编号")
    private String blngSrcId;

    @NotNull
    @ApiModelProperty(value="通道编号")
    private String galleryId;

    @Override
    public void validateParam() {
        ParamValidateUtils.validate(this);
    }
}