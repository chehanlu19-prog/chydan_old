package com.sunyard.woopay.data.po;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @description:金融监控看板查询返回Dto
 * @author: ali.lv
 * @create: 2022/06/14 9:11 下午
 **/
@Data
@ApiModel(value = "金融监控")
public class FinanceControlQueryResultPo {

	/**
	 * 放款总金额
	 */
	@ApiModelProperty(value="放款总金额")
	private BigDecimal loanTotalAmt;

	/**
	 * 回款总金额
	 */
	@ApiModelProperty(value="回款总金额")
	private BigDecimal returnTotalAmt;

	/**
	 * 在贷余额
	 */
	@ApiModelProperty(value="在贷余额")
	private BigDecimal onloanTotalAmt;

	/**
	 * 提前还款订单数
	 */
	@ApiModelProperty(value="提前还款订单数")
	private Integer prepayOrderNum;

	/**
	 * 提前还款订单人数
	 */
	@ApiModelProperty(value="提前还款订单人数")
	private Integer prepayCustNum;

	/**
	 * 当日提前清账数
	 */
	@ApiModelProperty(value="当日提前清账数")
	private Integer todayEarlyclearNum;

	/**
	 * 当日提前清账人数
	 */
	@ApiModelProperty(value="当日提前清账人数")
	private Integer todayEarlyclearCustNum;

	/**
	 * 累计提前清账数
	 */
	@ApiModelProperty(value="累计提前清账数")
	private Integer cusumEarlyclearNum;

	/**
	 * 逾期订单数
	 */
	@ApiModelProperty(value="逾期订单数")
	private Integer ovdOrderNum;

	/**
	 * 逾期订单人数
	 */
	@ApiModelProperty(value="逾期订单人数")
	private Integer ovdCustNum;

	/**
	 * 逾期总金额
	 */
	@ApiModelProperty(value="逾期总金额")
	private BigDecimal ovdTotalAmt;

	/**
	 * 当日在逾期状态订单数
	 */
	@ApiModelProperty(value="当日在逾期状态订单数")
	private Integer todayOvdOrderNum;

	/**
	 * 累计逾期总金额
	 */
	@ApiModelProperty(value="累计逾期总金额")
	private BigDecimal cusumOverdueAmt;

	/**
	 * 当日逾期还款订单数
	 */
	@ApiModelProperty(value="当日逾期还款订单数")
	private Integer ovdRepayOrderNum;

	/**
	 * 当日逾期还款订单人数
	 */
	@ApiModelProperty(value="当日逾期还款订单人数")
	private Integer ovdRepayCustNum;

	/**
	 * 当日逾期还款金额
	 */
	@ApiModelProperty(value="当日逾期还款金额")
	private BigDecimal ovdRepayAmt;

	/**
	 * 当日需回购金额
	 */
	@ApiModelProperty(value="当日需回购金额")
	private BigDecimal todayBuybackAmt;

	/**
	 * 累计逾期回购总金额
	 */
	@ApiModelProperty(value="累计逾期回购总金额")
	private BigDecimal cusumBuybackAmt;

	/**
	 * 累计放款金额
	 */
	@ApiModelProperty(value="累计放款金额")
	private BigDecimal cusumLoanAmt;

	/**
	 * 处于逾期状态总金额
	 */
	@ApiModelProperty(value="处于逾期状态总金额")
	private BigDecimal overdueStatusAmt;

	/**
	 * 金融监控日期
	 */
	@ApiModelProperty(value="金融监控日期")
	private LocalDate financeControlDate;
}
