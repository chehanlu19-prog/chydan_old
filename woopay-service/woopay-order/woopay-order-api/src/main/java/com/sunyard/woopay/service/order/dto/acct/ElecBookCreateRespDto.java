package com.sunyard.woopay.service.order.dto.acct;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 电子账簿
 * @author daoq.c
 * @date 2021-12-01 14:41:04
 */
@Data
@ApiModel(value = "电子账簿查询响应DTO")
public class ElecBookCreateRespDto {

    @ApiModelProperty(value="电子账户号")
    private String acctNo;

    @ApiModelProperty(value="电子账簿号")
    private String bookNo;

    @ApiModelProperty(value="电子账簿名称")
    private String bookName;

    @ApiModelProperty(value="电子账簿类型")
    private String bookType;
}
