package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 订单撤销响应参数
 * @date 2021-03-02 14:48:39
 */
@Data
@ApiModel(value = "订单撤销响应业务参数")
public class CancelOrderRespDto extends ApiRespContentDto {

	/**
	 * 请求订单号
	 */
	@ApiModelProperty(value="请求撤销单号")
	private String reqOrdId;

	/**
	 * 请求撤销单号
	 */
	@ApiModelProperty(value="请求撤销单号")
	private String reqRefOrdId;

	/**
	 * 撤销创建时间
	 */
	@ApiModelProperty(value="请求撤销单号")
	private String createTime;

}
