package com.sunyard.woopay.data.po;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @description:交易看板返回参数
 * @author: ali.lv
 * @create: 2022/5/7 9:15 下午
 **/
@Data
@ApiModel(value = "交易看板")
public class TrxQueryResultPo {

	/**
	 * 首付订单数
	 */
	@ApiModelProperty(value="首付订单数")
	private Integer payOrderNum;

	/**
	 * 首付订单人数
	 */
	@ApiModelProperty(value="首付订单人数")
	private Integer payCustNum;

	/**
	 * 交易总金额
	 */
	@ApiModelProperty(value="交易总金额")
	private BigDecimal trxTotalAmt;

	/**
	 * 动销商户数
	 */
	@ApiModelProperty(value="动销商户数")
	private Integer movepinContractorNum;

	/**
	 * 尾款订单数
	 */
	@ApiModelProperty(value="尾款订单数")
	private Integer balpmtOrderNum;

	/**
	 * 尾款订单人数
	 */
	@ApiModelProperty(value="尾款订单人数")
	private Integer balpmtCustNum;

	/**
	 * 交易退款总金额
	 */
	@ApiModelProperty(value="交易退款总金额")
	private BigDecimal refundTotalAmt;

	/**
	 * 首付退款总金额
	 */
	@ApiModelProperty(value="首付退款总金额")
	private BigDecimal payRefundAmt;

	/**
	 * 尾款退款总金额
	 */
	@ApiModelProperty(value="尾款退款总金额")
	private BigDecimal balpmtRefundAmt;

	/**
	 * 新授信用户交易订单数
	 */
	@ApiModelProperty(value="新授信用户交易订单数")
	private Integer newCustOrderNum;

	/**
	 * 交易日期
	 */
	@ApiModelProperty(value="交易日期")
	private LocalDateTime trxDate;
}
