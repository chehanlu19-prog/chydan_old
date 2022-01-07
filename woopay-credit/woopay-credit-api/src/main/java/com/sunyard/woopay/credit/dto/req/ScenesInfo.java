package com.sunyard.woopay.credit.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description:场景信息
 * @author: ali.lv
 * @create: 2022/1/4 1:44 下午
 **/
@Data
public class ScenesInfo {
	@ApiModelProperty(value="门店编号")
	private String storeId;

	@ApiModelProperty(value="门店名称")
	private String storeName;
}
