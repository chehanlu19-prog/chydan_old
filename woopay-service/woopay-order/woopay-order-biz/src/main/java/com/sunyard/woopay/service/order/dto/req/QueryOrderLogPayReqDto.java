package com.sunyard.woopay.service.order.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description:前端查询支付订单信息DTO
 * @Auther: zyf
 * @create: 2021/12/14
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class QueryOrderLogPayReqDto {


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
	 * 交易时间（yyyy-MM-dd HH:mm:ss）
	 */
	@ApiModelProperty(value = "交易时间")
	private List<String> requestTime;
	/**
	 * 商户编号
	 */
	@ApiModelProperty(value = "商户编号")
	private String merchantId;
	/**
	 * 商户名称
	 */
	@ApiModelProperty(value = "商户名称")
	private String merchantName;
	/**
	 * 订单状态
	 */
	@ApiModelProperty(value = "订单状态")
	private String orderStatus;

	/**
	 * 门店编号
	 */
	@ApiModelProperty(value="门店编号")
	private String storeId;

	/**
	 * 门店名称
	 */
	@ApiModelProperty(value="门店名称")
	private String storeName;

	@ApiModelProperty(value = "支付场景 00线上 /线下 01被扫 02主扫动态码 03 主扫静态码")
	private String bizScenes;

	/**
	 * 客户编号
	 */
	@ApiModelProperty(value = "客户编号")
	private String customerId;
}
