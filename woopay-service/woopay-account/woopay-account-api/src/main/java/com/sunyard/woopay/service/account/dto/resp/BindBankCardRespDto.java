package com.sunyard.woopay.service.account.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 绑定银行卡
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "绑定银行卡响应DTO")
public class BindBankCardRespDto {

    /**
     * 绑卡结果
     * 00-成功
     * 01-处理中
     * 02-待短信验证
     * 03-待被动打款验证
     * 04-被动已打款待验证
     * 99-失败
     */
    @ApiModelProperty(value = "绑卡结果, S-成功 F-失败")
    private String result;

    /**
     * 绑卡结果描述
     */
    @ApiModelProperty(value = "绑卡结果描述")
    private String resultMsg;
}