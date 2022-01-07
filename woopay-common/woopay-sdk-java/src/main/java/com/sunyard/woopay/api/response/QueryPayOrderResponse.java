package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

/**
 * @ClassName QueryPayOrderResponse
 * @PACKAGE_NAME: com.sunyard.woopay.api.response
 * @Description: 支付订单查询响应业务参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/2 19:26
 * @Version: V1.0
 */
@Data
public class QueryPayOrderResponse extends WoopayResponseContent {
	/**
	 * 外部订单号
	 */
	private String outOrderId;

	/**
	 * 平台订单号
	 */
	private String orderId;

	/**
	 * 客户信息
	 */
	private CustomerInfoDto customerInfoDto;

	/**
	 * 订单信息
	 */
	private QueryPayOrderRespOrderInfoDto orderInfoDto;

	/**
	 * 订单状态
	 */
	private String orderStatus;

	/**
	 * 对账单日期
	 */
	private String billDate;

	/**
	 * 订单创建时间
	 */
	private String createdTime;

	/**
	 * 订单支付时间
	 */
	private String orderPayTime;

	@Data
	public static class CustomerInfoDto{
		/**
		 * 客户编号
		 */
		private String customerId;

		/**
		 * 客户名称
		 */
		private String customerName;
	}
	@Data
	public static class QueryPayOrderRespOrderInfoDto{
		/**
		 * 订单标题
		 */
		private String subject;

		/**
		 * 订单总金额
		 */
		private String sumAmt;

		/**
		 * 订单应付金额
		 */
		private String orderPayAmt;

		/**
		 * 收款账簿号
		 */
		private String inAcctNo;

		/**
		 * 商户编号
		 */
		private String merchantId;

		/**
		 * 商户名称
		 */
		private String merchantName;

		/**
		 * 禁用分期标识
		 */
		private String disableStg;
	}
}
