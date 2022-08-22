package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;


/**
 * @Description 订单实际调整信息
 * @Author : zyf
 * @Date : 2022/01/22
 * @Version : 1.0
 */
@Data
@ApiModel(value = "订单实际调整信息")
public class ActualAdjustDto {
	/**
	 * 调整流水编号
	 */
	@ApiModelProperty(value="调整流水编号")
	private String adjustMktId;

	/**
	 * 实际调整金额
	 */
	@ApiModelProperty(value="实际调整金额")
	private BigDecimal actualAdjustAmt;

	/**
	 * 调整流水调整值
	 */
	@ApiModelProperty(value="调整流水调整值")
	private BigDecimal adjustMktAmt;

	/**
	 * 出账账簿号
	 */
	@ApiModelProperty(value="出账账簿号")
	private String outAcctNo;

	/**
	 * 所属源类型
	 */
	@ApiModelProperty(value="所属源类型")
	private String blngSrcTp;

	/**
	 * 所属源编号
	 */
	@ApiModelProperty(value="所属源编号")
	private String blngSrcId;

}
