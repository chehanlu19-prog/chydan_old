package com.sunyard.woopay.service.account.dto.req;

import com.sunyard.woopay.common.core.dto.Validate;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 电子账簿
 * @author daoq.c
 * @date 2021-12-01 14:41:04
 */
@Data
@ApiModel(value = "电子账簿查询请求DTO")
public class ElecBookCreateReqDto implements Serializable,Validate {

    @ApiModelProperty(value="电子账户号")
    private String acctNo;

    @ApiModelProperty(value="电子账簿名称")
    private String bookName;

    @ApiModelProperty(value="电子账簿类型：01-收款账簿，02-退款备付金账簿，03-营销账簿，04-服务费账簿，05-营销账簿")
    private String bookType;

    @Override
    public void validateParam() {
        // TODO 参数校验

    }
}