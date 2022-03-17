package com.sunyard.woopay.service.account.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 资金分账
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "资金结算响应DTO")
public class SettleBalanceRespDto {

    @ApiModelProperty(value = "结算结果, S-成功 F-失败")
    private String result;

    @ApiModelProperty(value = "结算结果描述")
    private String resultMsg;

    @ApiModelProperty(value="实结金额")
    private String actualSettleAmount;
}
