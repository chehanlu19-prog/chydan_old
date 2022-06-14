package com.sunyard.woopay.service.order.dto.resp;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Description:商户明细看板导出
 * User: li.xiang
 * Date:2022/6/1 11:03
 */
@Data
@ApiModel(value = "商户明细看板导出")
// 头字体设置成20
@HeadFontStyle(fontHeightInPoints = 10)
// 内容字体设置成20
@ContentFontStyle(fontHeightInPoints = 10)
@ContentRowHeight(20)
@HeadRowHeight(20)
@ColumnWidth(15)
public class MchDetailExportRespDto {

	/**
	 * 商户信息日期
	 */
	@ApiModelProperty(value="商户信息日期")
	@ExcelProperty("日期")
	private String mchDetailDate;

	/**
	 * 商户编号
	 */
	@ApiModelProperty(value="商户编号")
	@ExcelProperty("商户编号")
	private String merchantId;

	/**
	 * 商户名称
	 */
	@ApiModelProperty(value="商户名称")
	@ExcelProperty("商户名称")
	private String merchantName;

	/**
	 * 商户主体名称
	 */
	@ApiModelProperty(value="商户主体名称")
	@ExcelProperty("商户主体名称")
	private String merchantMainName;

	/**
	 * 服务费费率
	 */
	@ApiModelProperty(value="服务费费率")
	@ExcelProperty("服务费费率")
	private String serviceFee;

	/**
	 * 返佣费率
	 */
	@ApiModelProperty(value="返佣费率")
	@ExcelProperty("返佣费率")
	private String rakeBakeFee;

	/**
	 * 服务费收入
	 */
	@ApiModelProperty(value="服务费收入")
	@ExcelProperty("拆蛋服务费收入")
	private String serviceFeeIncome;

	/**
	 * 商户交易订单数
	 */
	@ApiModelProperty(value="商户交易订单数")
	@ExcelProperty("商户交易订单数")
	private Integer payOrderNum;

	/**
	 * 商户交易金额
	 */
	@ApiModelProperty(value="商户交易金额")
	@ExcelProperty("商户交易金额")
	private String payTotalAmt;

	/**
	 * 客单价
	 */
	@ApiModelProperty(value="客单价")
	@ExcelProperty("客单价")
	private String custUnitPrice;

	/**
	 * 商户退款订单数
	 */
	@ApiModelProperty(value="商户退款订单数")
	@ExcelProperty("商户退款订单数")
	private Integer refundOrderNum;

	/**
	 * 商户退款金额
	 */
	@ApiModelProperty(value="商户退款金额")
	@ExcelProperty("商户退款金额")
	private String refundTotalAmt;

	/**
	 * 商户线上订单数
	 */
	@ApiModelProperty(value="商户线上订单数")
	@ExcelProperty("商户线上订单数")
	private Integer onlineOrderNum;

	/**
	 * 商户门店订单数
	 */
	@ApiModelProperty(value="商户门店订单数")
	@ExcelProperty("商户门店订单数")
	private Integer storeOrderNum;

	/**
	 * 商户门店动销数
	 */
	@ApiModelProperty(value="商户门店动销数")
	@ExcelProperty("商户门店动销数")
	private Integer storeMovepinNum;


}
