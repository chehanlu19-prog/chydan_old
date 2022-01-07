package com.sunyard.woopay.service.order.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description:前端查询分账流水信息DTO
 * @Auther: zyf
 * @create: 2022/01/07
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class QueryOrderLogSplitReqDto {

	/**
	 * 分账记录编号
	 */
	@ApiModelProperty(value="分账记录编号")
	private String splitId;


	/**
	 * 所属订单编号
	 */
	@ApiModelProperty(value="所属订单编号")
	private String orderId;

	/**
	 * 所属调整订单编号
	 */
	@ApiModelProperty(value="所属调整订单编号")
	private String adjustId;

	/**
	 * 分账类型
	 */
	@ApiModelProperty(value="分账类型")
	private String splitType;

	/**
	 * 分账状态
	 */
	@ApiModelProperty(value="分账状态")
	private String splitStatus;

	/**
	 * 创建时间
	 */
	@ApiModelProperty(value="创建时间")
	private List<String> createdTime;


}
