package com.sunyard.woopay.service.order.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description：静态码查询订单信息DTO
 * @Auther: hwx
 * @create: 2022/01/10
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class PayStaticOrderQueryReqDto {
    /**
     * 订单编号
     */
    @ApiModelProperty(value = "订单编号")
    private String orderId;
    /**
     * 外部订单编号
     */
    @ApiModelProperty(value = "外部订单编号")
    private String outOrderId;

	/**
	 * 外部订单编号
	 */
	@ApiModelProperty(value = "发起方源编号")
	private String sourceId;

    /**
     * 构造器
     *
     * @param outOrderId
     * @return
     */
    public static PayStaticOrderQueryReqDto build(String outOrderId,String sourceId) {
        return new PayStaticOrderQueryReqDto(null, outOrderId,sourceId);
    }

    /**
     * 构造器2
     * @param orderId
     * @param outOrderId
     * @return
     */
    public static PayStaticOrderQueryReqDto build(String orderId, String outOrderId,String sourceId) {
        return new PayStaticOrderQueryReqDto(orderId, outOrderId,sourceId);
    }
}
