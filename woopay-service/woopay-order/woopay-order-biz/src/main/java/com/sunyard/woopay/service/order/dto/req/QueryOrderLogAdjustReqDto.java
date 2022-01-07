package com.sunyard.woopay.service.order.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description:前端查询订单调整信息DTO
 * @Auther: zyf
 * @create: 2022/01/06
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class QueryOrderLogAdjustReqDto {

    /**
     * 所属订单编号
     */
    @ApiModelProperty(value = "所属订单编号")
    private String orderId;


}
