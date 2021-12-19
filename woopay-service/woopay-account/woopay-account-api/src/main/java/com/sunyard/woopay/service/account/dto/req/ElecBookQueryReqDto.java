package com.sunyard.woopay.service.account.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 电子账簿查询
 * @author daoq.c
 * @date 2021-12-01 14:41:04
 */
@Data
@ApiModel(value = "电子账簿查询请求DTO")
public class ElecBookQueryReqDto implements Serializable,Validate {

    @NotNull
    @ApiModelProperty(value="电子账簿号")
    private String bookNo;

    @Override
    public void validateParam() {
        ParamValidateUtils.validate(this);
    }
}