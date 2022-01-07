package com.sunyard.woopay.service.order.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description:查询还款订单信息DTO
 * @Auther: li.xiang
 * @create: 2021/11/29
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class RePayOrderQueryReqDto {
    /**
     * 订单编号
     */
    @ApiModelProperty(value = "平台编号")
    private String orderId;
    /**
     * 外部订单编号
     */
    @ApiModelProperty(value = "外部订单编号")
    private String outOrderId;

    /**
     * 构造器
     *
     * @param outOrderId
     * @return
     */
    public static RePayOrderQueryReqDto build(String outOrderId) {
        return new RePayOrderQueryReqDto(null, outOrderId);
    }

    /**
     * 构造器2
     * @param orderId
     * @param outOrderId
     * @return
     */
    public static RePayOrderQueryReqDto build(String orderId, String outOrderId) {
        return new RePayOrderQueryReqDto(orderId, outOrderId);
    }
}
