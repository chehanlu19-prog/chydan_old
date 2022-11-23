package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @Description @ApiModel(value = "合同下载")
 * @Author : taoye
 * @Date : 2022/04/1 2:18
 * @Version : 1.0
 */
@Data
@ApiModel(value = "合同下载")
public class UserContractDownDto implements ApiReqContentDto {

	@ApiModelProperty("订单id")
	private String orderId;

	@ApiModelProperty("用户id")
	private String customerId;

	@ApiModelProperty("合同id")
	private String contractId;

	@Override
	public void validateParam() {

	}
}
