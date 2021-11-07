package com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 验证码获取响应参数
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Getter
@Setter
@ApiModel(value = "验证码获取响应参数")
public class BalanceSmsCodeProvideRespDto {

    /**
     * 用户ID
     */
    @ApiModelProperty(value="用户ID")
    private String bizUserId;

    /**
     * 电子账簿ID
     */
    @ApiModelProperty(value="电子账簿ID")
    private String balanceAcctId;

    /**
     * 获取状态
     */
    @ApiModelProperty(value="获取状态（S-成功 F-失败）")
    private String status;

}
