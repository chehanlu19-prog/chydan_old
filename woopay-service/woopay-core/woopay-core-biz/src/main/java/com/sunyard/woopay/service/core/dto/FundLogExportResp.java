package com.sunyard.woopay.service.core.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.*;
import com.sunyard.woopay.service.core.utils.ActionConverter;
import com.sunyard.woopay.service.core.utils.FundStatusConverter;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @description:资金操作记录导出
 * @author: hwx
 * @create: 2023/02/06
 **/
@Data
@ApiModel(value = "资金操作记录导出")
// 头字体设置成20
@HeadFontStyle(fontHeightInPoints = 10)
// 内容字体设置成20
@ContentFontStyle(fontHeightInPoints = 10)
@ContentRowHeight(20)
@HeadRowHeight(20)
@ColumnWidth(15)
public class FundLogExportResp {

	/**
	 * 操作时间
	 */
	@ApiModelProperty(value="操作时间")
	@ExcelProperty(value = "操作时间",index = 0)
	private String operateTime;


	/**
	 * 操作人
	 */
	@ApiModelProperty(value="操作人")
	@ExcelProperty(value = "操作人",index = 1)
	private String operatorName;

	/**
	 * 操作类型
	 */
	@ApiModelProperty(value="操作类型")
	@ExcelProperty(value = "操作类型",index = 2,converter = ActionConverter.class)
	private String actionType;

//	/**
//	 * 付款方
//	 */
//	@ApiModelProperty(value="付款方")
//	@ExcelProperty(value = "付款方",index = 3)
//	private String payerName;
//
//
//	/**
//	 * 收款方
//	 */
//	@ApiModelProperty(value="收款方")
//	@ExcelProperty(value = "收款方",index = 4)
//	private String cashierName;

	/**
	 * 操作金额
	 */
	@ApiModelProperty(value="操作金额")
	@ExcelProperty(value = "操作金额",index = 3)
	private String actionAmt;

	/**
	 * 操作金额
	 */
	@ApiModelProperty(value="手续费")
	@ExcelProperty(value = "手续费",index = 4)
	private String feeAmt;

	/**
	 * 订单状态
	 */
	@ApiModelProperty(value="订单状态")
	@ExcelProperty(value = "订单状态",index = 5,converter = FundStatusConverter.class)
	private String orderStatus;


}
