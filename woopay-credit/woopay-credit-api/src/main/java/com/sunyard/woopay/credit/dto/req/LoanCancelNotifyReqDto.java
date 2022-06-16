package com.sunyard.woopay.credit.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * @author taoye
 * @version 1.0
 * @desc 放款取消通知-管理端分页查询
 * @date 2022/6/14 14:37
 */
@Data
public class LoanCancelNotifyReqDto {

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
	 * 资方id
	 */
	@ApiModelProperty(value = "资方id")
	private String funderId;

	/**
	 * 订单号
	 */
	@ApiModelProperty(value = "订单号")
	private String orderId;

	/**
	 * 收买撤销通知起始时间
	 */
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@ApiModelProperty(value = "收买撤销通知起始时间")
	private LocalDate startDate;

	/**
	 * 收买撤销通知结束时间
	 */
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@ApiModelProperty(value = "收买撤销通知结束时间")
	private LocalDate endDate;
}
