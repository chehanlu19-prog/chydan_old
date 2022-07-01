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
	 * 通知日期
	 */
	@ApiModelProperty(value = "通知日期")
	@ExcelProperty("通知日期")
	private String changedTime;

	/**
	 * 资方名称
	 */
	@ApiModelProperty(value = "资方名称")
	@ExcelProperty("资方名称")
	private String funderName;

	/**
	 * 资方编号
	 */
	@ApiModelProperty(value = "资方编号")
	@ExcelProperty("资方编号")
	private String funderId;

	/**
	 * 业务受理单号
	 */
	@ApiModelProperty(value = "业务受理单号")
	@ExcelProperty("业务受理单号")
	private String orderId;

	/**
	 * 商户订单号
	 */
	@ApiModelProperty(value = "商户订单号")
	@ExcelProperty("商户订单号")
	private String outOrderId;

	/**
	 * 交易日期
	 */
	@ApiModelProperty(value = "交易日期")
	@ExcelProperty("交易日期")
	private String orderPayTime;

	/**
	 * 用户id
	 */
	@ApiModelProperty(value = "用户id")
	@ExcelProperty("用户id")
	private String customerId;

	/**
	 * 还款计划
	 */
	@ApiModelProperty(value = "还款计划")
	@ExcelProperty("还款计划")
	private String repayPlanList;

	/**
	 * 金额
	 */
	@ApiModelProperty(value = "金额")
	@ExcelProperty("金额")
	private String refundAmt;

	/**
	 * 状态
	 */
	@ApiModelProperty(value = "状态")
	@ExcelProperty("状态")
	private String status;

}
