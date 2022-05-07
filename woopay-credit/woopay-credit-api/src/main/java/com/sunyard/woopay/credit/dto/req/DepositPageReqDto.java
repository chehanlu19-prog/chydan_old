package com.sunyard.woopay.credit.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * @author taoye
 * @version 1.0
 * @desc 保证金流水分页查询
 * @date 2022/5/6 10:44
 */
@Data
public class DepositPageReqDto {

	/**
	 * 当前页数
	 */
	@ApiModelProperty(value = "当前页数")
	private String current;

	/**
	 * 页面大小
	 */
	@ApiModelProperty(value = "页面大小")
	private String size;
	/**
	 * 资方名称
	 */
	@ApiModelProperty(value = "资方名称")
	private String funderName;

	/**
	 * 记账类型
	 */
	@ApiModelProperty(value = "记账类型")
	private String noticeType;
	/**
	 * 开始时间
	 */
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@ApiModelProperty(value = "开始时间")
	private LocalDate startDate;

	/**
	 * 结束时间
	 */
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@ApiModelProperty(value = "结束时间")
	private LocalDate endDate;
}
