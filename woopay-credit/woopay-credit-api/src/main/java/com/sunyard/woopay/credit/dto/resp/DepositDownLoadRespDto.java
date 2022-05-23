package com.sunyard.woopay.credit.dto.resp;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author taoye
 * @version 1.0
 * @desc 保证金流水下载
 * @date 2022/5/9 19:05
 */
@Data
// 头字体设置成20
@HeadFontStyle(fontHeightInPoints = 10)
// 内容字体设置成20
@ContentFontStyle(fontHeightInPoints = 10)
@ContentRowHeight(40)
@HeadRowHeight(40)
@ColumnWidth(25)
public class DepositDownLoadRespDto {

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@ExcelProperty("保证金记录编号")
	private String id;

	/**
	 * 通知类型，1-冻结 2-逾期抵扣 3-收买撤销抵扣 4-解冻  5-充值 6-收买撤销解冻
	 */
	@ApiModelProperty(value = "通知类型，1-冻结 2-逾期抵扣 3-收买撤销抵扣 4-解冻 5-充值 6-收买撤销解冻")
	@ExcelProperty("记账类型")
	private String noticeType;

	/**
	 * 资方id,与core_organ_info的organ_id关联
	 */
	@ApiModelProperty(value = "资方id,与core_organ_info的organ_id关联")
	@ExcelProperty("资方账号")
	private String funderId;

	/**
	 * 资方名称
	 */

	@ApiModelProperty(value = "资方名称")
	@ExcelProperty("资方名称")
	private String funderName;

	/**
	 * 可用余额变动的金额，带负号表示减少，无符号表示增多
	 */
	@ApiModelProperty(value = "可用余额变动的金额，带负号表示减少，无符号表示增多")
	@ExcelProperty("可用金额变动")
	private String changeUsableAmt;

	/**
	 * 冻结金额变动的金额，带负号表示减少，无符号表示增多
	 */
	@ApiModelProperty(value = "冻结金额变动的金额，带负号表示减少，无符号表示增多")
	@ExcelProperty("冻结金额变动")
	private String changeFrozenAmt;

	/**
	 * 订单号
	 */
	@ApiModelProperty(value = "订单号")
	@ExcelProperty("关联订单号")
	private String orderId;

	/**
	 * 还款计划列表
	 */
	@ApiModelProperty(value = "还款计划列表")
	@ExcelProperty("关联还款计划")
	private String repayPlanList;

	/**
	 * 操作者 默认系统
	 */
	@ApiModelProperty(value = "操作者")
	@ExcelProperty("操作人")
	private String operator;

	/**
	 * 变动发生时间
	 */
	@ApiModelProperty(value = "变动发生时间")
	@ExcelProperty("操作日期")
	private String changedTime;

	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	@ExcelProperty("备注")
	private String remark;

}
