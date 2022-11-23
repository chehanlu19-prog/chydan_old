package com.sunyard.woopay.exchange.dto.order.repay;

import com.sunyard.woopay.exchange.dto.order.RepaymentOrderInfoList;
import com.sunyard.woopay.exchange.dto.order.query.CustomerInfo;
import com.sunyard.woopay.exchange.dto.order.query.DiscountInfoList;
import lombok.Data;

import java.util.List;

/**
 * @author ：ali.lv
 * @date ：Created in 2022/8/29
 * @description：还款订单查询
 * @modified By：
 * @version: 1.0
 */
@Data
public class QueryRepayResDto {

	/**
	 * 还款订单号
	 */
	private String repayOrderId;

	/**
	 * 付款金额
	 */
	private String paidAmt;

	/**
	 * 应还金额
	 */
	private String repayAmt;

	/**
	 * 营销金额
	 */
	private String discountAmt;

	/**
	 * 逾期金额
	 */
	private String overdueAmt;

	/**
	 * 还款状态
	 */
	private String repayStatus;

	/**
	 * 还款结果信息
	 */
	private List<RepaymentOrderInfoList> orderInfoList;

	/**
	 * 客户信息
	 */
	private CustomerInfo customerInfo;

	/**
	 * 营销调整信息
	 */
	private List<DiscountInfoList> discountInfoList;
}
