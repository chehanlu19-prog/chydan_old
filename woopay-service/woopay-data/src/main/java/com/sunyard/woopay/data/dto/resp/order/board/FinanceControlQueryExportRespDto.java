package com.sunyard.woopay.data.dto.resp.order.board;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @description:金融监控看板返回参数
 * @author: ali.lv
 * @create: 2022/5/7 9:20 下午
 **/
@Data
@ApiModel(value = "金融监控看板")
// 头字体设置成20
@HeadFontStyle(fontHeightInPoints = 10)
// 内容字体设置成20
@ContentFontStyle(fontHeightInPoints = 10)
@ContentRowHeight(20)
@HeadRowHeight(20)
@ColumnWidth(15)
public class FinanceControlQueryExportRespDto {

	/**
	 * 金融监控日期
	 */
	@ExcelProperty("日期")
	@ApiModelProperty(value="金融监控日期")
	private String financeControlDate;

	/**
	 * 资方名称
	 */
	@ExcelProperty("资方名称")
	@ApiModelProperty(value="资方名称")
	private String funderName;

	/**
	 * 放款总金额
	 */
	@ExcelProperty("放款总金额")
	@ApiModelProperty(value="放款总金额")
	private String loanTotalAmt;

	/**
	 * 回款总金额
	 */
	@ExcelProperty("回款总金额")
	@ApiModelProperty(value="回款总金额")
	private String returnTotalAmt;

	/**
	 * 在贷余额
	 */
	@ExcelProperty("累计在贷余额")
	@ApiModelProperty(value="在贷余额")
	private String onLoanAmt;

	/**
	 * 提前还款订单数
	 */
	@ExcelProperty("当日提前还款订单数")
	@ApiModelProperty(value="提前还款订单数")
	private Integer prepayOrderNum;

	/**
	 * 提前还款订单人数
	 */
	@ExcelProperty("当日提前还款订单人数")
	@ApiModelProperty(value="提前还款订单人数")
	private Integer prepayCustNum;

	/**
	 * 当日提前清账数
	 */
	@ExcelProperty("当日提前清账数")
	@ApiModelProperty(value="当日提前清账数")
	private String todayEarlyclearNum;

	/**
	 * 当日提前清账人数
	 */
	@ExcelProperty("当日提前清账人数")
	@ApiModelProperty(value="当日提前清账人数")
	private String todayEarlyclearCustNum;

	/**
	 * 累计提前清账比例
	 */
	@ExcelProperty("累计提前清账比例")
	@ApiModelProperty(value="累计提前清账比例")
	private String cusumEarlyclearRate;

	/**
	 * 逾期订单数
	 */
	@ExcelProperty("当日新增逾期订单数")
	@ApiModelProperty(value="逾期订单数")
	private Integer ovdOrderNum;

	/**
	 * 逾期订单人数
	 */
	@ExcelProperty("当日新增逾期订单人数")
	@ApiModelProperty(value="逾期订单人数")
	private Integer ovdCustNum;

	/**
	 * 逾期总金额
	 */
	@ExcelProperty("当日新增逾期金额")
	@ApiModelProperty(value="逾期总金额")
	private String ovdTotalAmt;

	/**
	 * 累计逾期总金额
	 */
	@ExcelProperty("累计逾期总金额")
	@ApiModelProperty(value="累计逾期总金额")
	private String cusumOverdueAmt;

	/**
	 * 当日逾期还款订单数
	 */
	@ExcelProperty("当日逾期还款订单数")
	@ApiModelProperty(value="当日逾期还款订单数")
	private Integer ovdRepayOrderNum;

	/**
	 * 当日逾期还款订单人数
	 */
	@ExcelProperty("逾期还款人数")
	@ApiModelProperty(value="当日逾期还款订单人数")
	private Integer ovdRepayCustNum;

	/**
	 * 当日逾期还款金额
	 */
	@ExcelProperty("逾期还款总金额")
	@ApiModelProperty(value="当日逾期还款金额")
	private String ovdRepayAmt;

	/**
	 * 当日需回购金额
	 */
	@ExcelProperty("当日需回购金额")
	@ApiModelProperty(value="当日需回购金额")
	private String todayBuybackAmt;

	/**
	 * 累计逾期回购总金额
	 */
	@ExcelProperty("累计逾期回购总金额")
	@ApiModelProperty(value="累计逾期回购总金额")
	private String cusumBuybackAmt;

	/**
	 * 风险投资比率
	 */
	@ExcelProperty("风险资产比率")
	@ApiModelProperty(value="风险投资比率")
	private String riskInvestmentRate;

	/**
	 * 逾期率(金融口径)
	 */
	@ExcelProperty("逾期率(金融口径)")
	@ApiModelProperty(value="逾期率(金融口径)")
	private String overdueRate;

	/**
	 * 逾期率(gmv口径)
	 */
	@ExcelProperty("逾期率(gmv口径)")
	@ApiModelProperty(value="逾期率(gmv口径)")
	private String overdueGmvRate;
}
