package com.sunyard.woopay.credit.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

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
	 * 资方id
	 */
	@ApiModelProperty(value = "资方id")
	private String funderId;

	/**
	 * 记账类型
	 */
	@ApiModelProperty(value = "记账类型")
	private String noticeType;

	/**
	 * 订单号
	 */
	@ApiModelProperty(value = "订单号")
	private String orderId;
	/**
	 * 开始日期
	 */
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@ApiModelProperty(value = "开始时间")
	private LocalDate startDate;

	/**
	 * 结束日期
	 */
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@ApiModelProperty(value = "结束时间")
	private LocalDate endDate;

	/**
	 * 开始日期时间
	 */
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "开始日期时间")
	private LocalDateTime startTime;

	/**
	 * 结束日期时间
	 */
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "结束日期时间")
	private LocalDateTime endTime;

	/**
	 * 记账方 F-资方 P-平台
	 */
	@ApiModelProperty(value = "操作类型")
	private String operator;
}
