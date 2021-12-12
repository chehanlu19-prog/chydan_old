package com.sunyard.woopay.service.account.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 绑卡确认
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "绑卡确认响应DTO")
public class BindBankCardConfirmRespDto {

    @ApiModelProperty(value = "绑卡确认结果, S-成功 F-失败")
    private String result;

    @ApiModelProperty(value = "绑卡确认结果描述")
    private String resultMsg;

}