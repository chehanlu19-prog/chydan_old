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
     */
    @ApiModelProperty(value = "绑卡结果, S-成功 F-失败")
    private String result;

    /**
     * 绑卡结果描述
     */
    @ApiModelProperty(value = "绑卡结果描述")
    private String resultMsg;

    /**
     * 文件流水号
     */
    @ApiModelProperty(value = "文件流水号")
    private String fileId;

    /**
     * 绑卡成功
     * @param fileId
     * @return
     */
    public static BindBankCardRespDto ok(String fileId) {
        return new BindBankCardRespDto("S", "绑卡成功", fileId);
    }

    /**
     * 绑卡失败
     * @return
     */
    public static BindBankCardRespDto failed() {
        return new BindBankCardRespDto("F", "绑卡失败", null);
    }

}