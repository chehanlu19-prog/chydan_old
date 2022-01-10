package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.annotation.NotNull;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * @Description 推广信息
 * @Author : hwx
 * @Date : 2022/01/10
 * @Version : 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "推广信息")
public class PromotionInfoDto {

	/**
	 * 店员编号
	 */
	@MaxLength(64)
	@ApiModelProperty(value = "店员编号")
	private String staffId;
}
