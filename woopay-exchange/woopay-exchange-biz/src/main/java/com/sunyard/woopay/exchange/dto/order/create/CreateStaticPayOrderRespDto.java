package com.sunyard.woopay.exchange.dto.order.create;


import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @Description 支付订单预创建
 * @Author : zyf
 * @Date : 2021/11/22 15:11
 * @Version : 1.0
 */
@Data
@ApiModel(value = "支付订单预创建响应业务参数")
public class CreateStaticPayOrderRespDto extends ApiRespContentDto {

	/**
	 * 处理结果
	 */
	@ApiModelProperty(value="处理结果")
	private String result;

	/**
	 * 结果描述
	 */
	@ApiModelProperty(value="结果描述")
	private String resultMsg;

	/**
	 * orderId
	 */
	@ApiModelProperty(value="orderId")
	private String orderId;




}
