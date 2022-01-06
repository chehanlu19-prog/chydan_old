package com.sunyard.woopay.service.account.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 统计账户在途资金
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@ApiModel(value = "统计账户在途资金响应DTO")
public class CountOutPendAmtRespDto implements Serializable {

    @ApiModelProperty(value = "统计结果：S-成功 F-失败")
    private String result;

    @ApiModelProperty(value = "统计结果描述")
    private String resultMsg;

    @ApiModelProperty(value = "账户在途资金")
    private BigDecimal outPendAmt;

}