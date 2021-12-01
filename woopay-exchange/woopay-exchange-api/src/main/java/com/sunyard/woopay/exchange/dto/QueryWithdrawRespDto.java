package com.sunyard.woopay.exchange.dto;


import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;


/**
 * @Description 提现查询
 * @Author : zyf
 * @Date : 2021/11/28 09:49
 * @Version : 1.0
 */
@Data
@ApiModel(value = "提现查询响应业务参数")
public class QueryWithdrawRespDto extends ApiRespContentDto {

	/**
	 * 外部提现订单号
	 */
	@ApiModelProperty(value="外部提现订单号")
	private String outWithdrawId;

	/**
	 * 提现订单号
	 */
	@ApiModelProperty(value="提现订单号")
	private String withdrawId;

	/**
	 * 提现金额
	 */
	@ApiModelProperty(value="提现金额")
	private BigDecimal amt;

	/**
	 * 交易状态
	 */
	@ApiModelProperty(value="交易状态")
	private String status;

	/**
	 * 提现订单创建时间
	 */
	@ApiModelProperty(value="提现订单创建时间")
	private LocalDateTime createdTime;


}
