package com.sunyard.woopay.service.account.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户信息查询
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "用户信息查询请求参数")
public class AcctInfoReqDto {

    @ApiModelProperty(value = "用户 ID")
    private String userID;
}
