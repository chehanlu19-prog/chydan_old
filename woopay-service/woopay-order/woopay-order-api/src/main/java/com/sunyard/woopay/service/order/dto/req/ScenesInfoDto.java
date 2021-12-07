package com.sunyard.woopay.service.order.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description 场景信息
 * @Author : zyf
 * @Date : 2021/11/22 10:51:00
 * @Version : 1.0
 */
@Data
@ApiModel(value = "场景信息")
public class ScenesInfoDto {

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
}
