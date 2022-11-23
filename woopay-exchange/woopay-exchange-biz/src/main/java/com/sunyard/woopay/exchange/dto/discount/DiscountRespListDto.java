package com.sunyard.woopay.exchange.dto.discount;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description 营销调整
 * @Author : ali.lv
 * @Date : 2021/11/26 16:33
 * @Version : 1.0
 */
@Data
@ApiModel(value = "营销调整")
public class DiscountRespListDto {
	/**
	 * 调整流水编号
	 */
	@ApiModelProperty(value="调整流水编号")
	private String discountMktId;

	/**
	 * 实际调整金额
	 */
	@ApiModelProperty(value="实际调整金额")
	private String actualDiscountAmt;

	/**
	 * 营销调整类型
	 */
	@ApiModelProperty(value="营销调整类型")
	private String discountType;

	/**
	 * 状态
	 */
	@ApiModelProperty(value="状态")
	private String status;
}
