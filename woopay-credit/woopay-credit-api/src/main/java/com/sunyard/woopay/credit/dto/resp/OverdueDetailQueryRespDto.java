package com.sunyard.woopay.credit.dto.resp;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @description:逾期明细看板
 * @author: ali.lv
 * @create: 2022/5/7 9:32 下午
 **/
@Data
@ApiModel(value = "逾期明细看板")
// 头字体设置成20
@HeadFontStyle(fontHeightInPoints = 10)
// 内容字体设置成20
@ContentFontStyle(fontHeightInPoints = 10)
@ContentRowHeight(20)
@HeadRowHeight(20)
@ColumnWidth(15)
public class OverdueDetailQueryRespDto {
	/**
	 * 用户编号
	 */
	@ApiModelProperty(value="用户编号")
	@ExcelProperty("用户ID")
	private String customerId;

	/**
	 * 用户名称
	 */
	@ApiModelProperty(value="用户名称")
	@ExcelProperty("姓名")
	private String customerName;

	/**
	 * 身份证号码
	 */
	@ApiModelProperty(value="身份证号码")
	@ExcelProperty("身份证号码")
	private String idNo;

	/**
	 * 手机号码
	 */
	@ApiModelProperty(value="手机号码")
	@ExcelProperty("手机号码")
	private String phoneNumber;

	/**
	 * 订单号
	 */
	@ApiModelProperty(value="订单号")
	@ExcelProperty("订单号")
	private String payOrderId;

	/**
	 * 还款计划编号
	 */
	@ApiModelProperty(value="还款计划编号")
	@ExcelProperty("还款计划ID")
	private String repayPlanId;

	/**
	 * 当前期数
	 */
	@ApiModelProperty(value="当前期数")
	@ExcelProperty("逾期期数")
	private String currentDay;

	/**
	 * 逾期金额
	 */
	@ApiModelProperty(value="逾期金额")
	@ExcelProperty("逾期金额")
	private BigDecimal overdueAmt;

	/**
	 * 计划还款日期
	 */
	@ApiModelProperty(value="计划还款日期")
	@ExcelProperty("应还日期")
	private String planRepayDate;

	/**
	 * 逾期天数
	 */
	@ApiModelProperty(value="逾期天数")
	@ExcelProperty("已逾期天数")
	private String overdueDay;

	/**
	 * 授信额度
	 */
	@ApiModelProperty(value="授信额度")
	@ExcelProperty("授信额度")
	private BigDecimal defaultQuota;

	/**
	 * 已使用额度
	 */
	@ApiModelProperty(value="已使用额度")
	@ExcelProperty("已使用额度")
	private BigDecimal usedQuota;

	/**
	 * 曾用手机号
	 */
	@ApiModelProperty(value="曾用手机号")
	@ExcelProperty("曾用手机号")
	private String oldPhoneNumber;
}
