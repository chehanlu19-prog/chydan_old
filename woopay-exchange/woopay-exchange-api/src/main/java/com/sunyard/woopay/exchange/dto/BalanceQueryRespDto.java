package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author wd
 * @program: woopay
 * @description: 提现查询接口响应参数
 * @date 2021-05-11 10:05:34
 * @Version 1.0
 */
@Data
@ApiModel(value = "电子账簿查询接口响应业务参数")
public class BalanceQueryRespDto {

	/**
	 * 用户电子账簿
	 */
	@ApiModelProperty(value="用户电子账簿")
	private List<UserBalance> userBalances;

}
