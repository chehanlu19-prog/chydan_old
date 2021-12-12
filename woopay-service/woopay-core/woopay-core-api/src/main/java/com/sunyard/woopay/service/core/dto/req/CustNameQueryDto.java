package com.sunyard.woopay.service.core.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author jiy.fang
 * @description
 * @date 2021/12/6 15:22
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "客户名称查询")
public class CustNameQueryDto {

    @ApiModelProperty(value = "客户号")
    private String customerId;

    public static CustNameQueryDto build(String customerId) {
        return new CustNameQueryDto(customerId);
    }
}
