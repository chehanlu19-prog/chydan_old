package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.*;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @Description 订单调整信息
 * @Author : zyf
 * @Date : 2021/11/26 16:33
 * @Version : 1.0
 */
@Data
@ApiModel(value = "订单调整信息")
public class OrderAdjustDto{
	/**
	 * 调整流水编号
	 */
	@NotNull
	@Pattern(regexp = Regulars.regEx2)
	@RangeLength(min = 8, max = 128)
	@ApiModelProperty(value="调整流水编号")
	private String adjustMktId;

	/**
	 * 调整金额
	 */
	@NotNull
	@MaxLength(32)
	@Amount
	@ApiModelProperty(value="调整金额")
	private String adjustAmt;

	/**
	 * 出账账簿号
	 */
	@NotNull
	@Pattern(regexp = Regulars.regEx2)
	@RangeLength(min = 8, max = 64)
	@ApiModelProperty(value="出账账簿号")
	private String outAcctNo;

	/**
	 * 调整状态
	 */
	@ApiModelProperty(value="调整状态")
	private String status;

}
