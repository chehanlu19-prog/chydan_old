package com.sunyard.woopay.credit.dto.resp;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author taoye
 * @version 1.0
 * @desc 放款取消下载的响应dto
 * @date 2022/6/27 11:10
 */
@Data
// 头字体设置成20
@HeadFontStyle(fontHeightInPoints = 10)
// 内容字体设置成20
@ContentFontStyle(fontHeightInPoints = 10)
@ContentRowHeight(40)
@HeadRowHeight(40)
@ColumnWidth(25)
public class LoanCancelDownloadRespDto {

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@ExcelProperty("撤销放款记录编号")
	private String id;

	/**
	 * 资方编号
	 */
	@ApiModelProperty(value = "资方编号")
	@ExcelProperty("资方账号")
	private String funderId;

	/**
	 * 资方名称
	 */
	@ApiModelProperty(value = "资方名称")
	@ExcelProperty("资方名称")
	private String funderName;

	/**
	 * 订单号
	 */
	@ApiModelProperty(value = "订单号")
	@ExcelProperty("订单号")
	private String orderId;

	/**
	 * 收买撤销通知时间
	 */
	@ApiModelProperty(value = "收买撤销通知时间")
	@ExcelProperty("收买撤销通知时间")
	private String ChangedTime;

	/**
	 * 客户号
	 */
	@ApiModelProperty(value = "客户号")
	@ExcelProperty("客户号")
	private String customerId;

	/**
	 * 撤销金额
	 */
	@ApiModelProperty(value = "撤销金额")
	@ExcelProperty("撤销金额")
	private String refundAmt;

	/**
	 * 还款计划
	 */
	@ApiModelProperty(value = "还款计划")
	@ExcelProperty("还款计划")
	private String repayPlanList;

	/**
	 * 原因
	 */
	@ApiModelProperty(value = "原因")
	@ExcelProperty("原因")
	private String reason;

}
