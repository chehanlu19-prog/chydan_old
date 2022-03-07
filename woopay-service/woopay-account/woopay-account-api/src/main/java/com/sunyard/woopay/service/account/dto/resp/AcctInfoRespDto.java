package com.sunyard.woopay.service.account.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户信息查询响应参数
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "用户信息查询响应参数")
public class AcctInfoRespDto {

    @ApiModelProperty(value = "用户名称")
    private String userName;
    @ApiModelProperty(value = "用户 ID")
    private String userID;
    @ApiModelProperty(value = "可用账户余额 单位：元")
    private String balance;
    @ApiModelProperty(value = "到账余额 单位：元")
    private String receivedBalance;
    @ApiModelProperty(value = "在途余额 单位：元")
    private String receivableBalance;
    @ApiModelProperty(value = "冻结账户余额 单位：元")
    private String frozenAmount;
    @ApiModelProperty(value = "用户类型，10=个人用户，15=个体工商户用户，20=企业用户，40=匿名用户")
    private String userType;
    @ApiModelProperty(value = "账户状态：10=正常 30=冻结 35=止付")
    private String status;
}
