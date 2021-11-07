package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import io.swagger.annotations.ApiModel;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 主订单状态查询请求参数
 * @date 2021-06-09 11:15:23
 * @Version 1.0
 */
@Data
@ApiModel(value = "主订单状态查询请求参数")
public class OrdStatusReqDto implements BaseReqContentDto {

	@Override
	public void validateParam() {

	}
}
