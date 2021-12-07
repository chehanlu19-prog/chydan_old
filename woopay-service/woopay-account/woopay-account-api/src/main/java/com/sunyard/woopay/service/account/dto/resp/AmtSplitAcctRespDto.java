package com.sunyard.woopay.service.account.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 资金分账
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@ApiModel(value = "资金分账响应DTO")
public class AmtSplitAcctRespDto {

    @ApiModelProperty(value="记账流水号")
    private String acctId;

    @ApiModelProperty(value = "开户申请结果, S-成功 F-失败")
    private String result;

    @ApiModelProperty(value = "开户申请结果描述")
    private String resultMsg;
}
