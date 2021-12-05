package com.sunyard.woopay.service.account.dto.req;

import com.sunyard.woopay.common.core.dto.Validate;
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

    @ApiModelProperty(value="电子账簿号")
    private String bookNo;

    @Override
    public void validateParam() {
        // TODO 参数校验

    }
}