package com.sunyard.woopay.service.order.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Description:交易看板数据导出dto
 * User: li.xiang
 * Date:2022/5/31 18:04
 */
@Data
@ApiModel(value = "交易看板")
// 头字体设置成20
@HeadFontStyle(fontHeightInPoints = 10)
// 内容字体设置成20
@ContentFontStyle(fontHeightInPoints = 10)
@ContentRowHeight(20)
@HeadRowHeight(20)
@ColumnWidth(15)
public class TrxExportRespDto {
	/**
	 * 交易日期
	 */
	@ApiModelProperty(value="交易日期")
	@ExcelProperty("日期")
	private String trxDate;

	/**
	 * 首付订单数
	 */
	@ApiModelProperty(value="首付订单数")
	@ExcelProperty("首付订单数")
	private Integer payOrderNum;

	/**
	 * 首付订单人数
	 */
	@ApiModelProperty(value="首付订单人数")
	@ExcelProperty("首付订单人数")
	private Integer payCustNum;

	/**
	 * 交易总金额
	 */
	@ApiModelProperty(value="交易总金额")
	@ExcelProperty("交易总金额")
	private String trxTotalAmt;

	/**
	 * 动销商户数
	 */
	@ApiModelProperty(value="动销商户数")
	@ExcelProperty("动销商户数")
	private Integer movepinContractorNum;

	/**
	 * 7日动销商户数
	 */
	@ApiModelProperty(value="7日动销商户数")
	@ExcelProperty("7日动销商户数")
	private Integer sevenMovepinContractorNum;

	/**
	 * 尾款订单数
	 */
	@ApiModelProperty(value="尾款订单数")
	@ExcelProperty("尾款订单数")
	private Integer balpmtOrderNum;

	/**
	 * 尾款订单人数
	 */
	@ApiModelProperty(value="尾款订单人数")
	@ExcelProperty("尾款订单人数")
	private Integer balpmtCustNum;

	/**
	 * 笔单价
	 */
	@ApiModelProperty(value="笔单价")
	@ExcelProperty("笔单价")
	private String unitPrice;

	/**
	 * 客单价
	 */
	@ApiModelProperty(value="客单价")
	@ExcelProperty("客单价")
	private String custUnitPrice;

	/**
	 * 交易退款总金额
	 */
	@ApiModelProperty(value="交易退款总金额")
	@ExcelProperty("交易退款总金额")
	private String refundTotalAmt;

	/**
	 * 首付退款总金额
	 */
	@ApiModelProperty(value="首付退款总金额")
	@ExcelProperty("首付退款总金额")
	private String payRefundAmt;

	/**
	 * 尾款退款总金额
	 */
	@ApiModelProperty(value="尾款退款总金额")
	@ExcelProperty("尾款退款总金额")
	private String balpmtRefundAmt;

	/**
	 * 新授信用户交易占比
	 */
	@ApiModelProperty(value="新授信用户交易占比")
	@ExcelProperty("新授信用户交易占比")
	private String newCustOrderRate;




}
