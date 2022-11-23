package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import com.sunyard.woopay.api.dto.OrderInfoList;
import com.sunyard.woopay.api.dto.RepayResultInfo;
import lombok.Data;

import java.util.List;

/**
 * @author ：ali.lv
 * @date ：Created in 2022/8/29
 * @description：还款结果查询（支持合并还款）响应参数
 * @modified By：
 * @version: 1.0
 */
@Data
public class QueryRepayResultResponse  extends WoopayResponseContent {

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
	 * 还款结果信息
	 */
    private List<OrderInfoList> orderInfoList;

	/**
	 * 客户信息
	 */
	private CustomerInfo customerInfo;

	/**
	 * 营销调整信息
	 */
	private List<DiscountInfoList> discountInfoList;

	@Data
	public static class CustomerInfo{

		/**
		 * 客户ID
		 */
		private String customerId;

		/**
		 * 客户名称
		 */
		private String customerName;
		/**
		 * 客户名称
		 */
		private String customerPhone;
	}

	@Data
	public static class DiscountInfoList{
		/**
		 * 调整流水编号
		 */
		private String discountMktId;
		/**
		 * 营销类型
		 */
		private String discountType;
		/**
		 * 活动Id
		 */
		private String activity;
		/**
		 * 营销名称
		 */
		private String discountName;
		/**
		 * 出账帐薄号
		 */
		private String outAcctNo;
	}
}
