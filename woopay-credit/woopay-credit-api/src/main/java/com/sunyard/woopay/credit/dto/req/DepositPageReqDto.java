package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author taoye
 * @version 1.0
 * @desc 保证金流水分页查询
 * @date 2022/5/6 10:44
 */
@Data
public class DepositPageReqDto {

	/**
	 * 资方名称
	 */
	@NotNull
	@ApiModelProperty(value = "资方名称")
	private String funderName;

	/**
	 * 记账类型
	 */
	@NotNull
	@ApiModelProperty(value = "记账类型")
	private String noticeType;
	/**
	 * 开始时间
	 */
	@NotNull
	@ApiModelProperty(value = "开始时间")
	private String startDate;

	/**
	 * 结束时间
	 */
	@NotNull
	@ApiModelProperty(value = "结束时间")
	private String endDate;
}
