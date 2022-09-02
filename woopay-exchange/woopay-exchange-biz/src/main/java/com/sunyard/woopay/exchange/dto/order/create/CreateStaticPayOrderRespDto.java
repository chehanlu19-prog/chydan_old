package com.sunyard.woopay.exchange.dto.order.create;


import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @Description 支付订单预创建
 * @Author : zyf
 * @Date : 2021/11/22 15:11
 * @Version : 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "支付订单预创建响应业务参数")
public class CreateStaticPayOrderRespDto extends ApiRespContentDto {

	/**
	 * orderId
	 */
	@ApiModelProperty(value = "orderId")
	private String orderId;


}
