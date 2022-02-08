package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

import java.util.List;

/**
 * @ClassName PagingQueryPayOrderResponse
 * @PACKAGE_NAME: com.sunyard.woopay.api.response
 * @Description: 用户订单列表查询响应业务参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/5 16:27
 * @Version: V1.0
 */
@Data
public class PagingQueryPayOrderResponse extends WoopayResponseContent {

	/**
	 * 订单列表
	 */
	private List<PagingOrderRepayInfoDto> orderInfoList;

	@Data
	public static class PagingOrderRepayInfoDto{

		/**
		 * 外部订单号
		 */
		private String outOrderId;

		/**
		 * 订单号
		 */
		private String orderId;

		/**
		 * 支付类型
		 */
		private String bizType;

		/**
		 * 商户号
		 */
		private String merchantId;

		/**
		 * 业务渠道
		 */
		private String bizChannel;

		/**
		 * 订单总金额
		 */
		private String paySumAmt;

		/**
		 * 订单第一次支付金额
		 */
		private String payAmt;

		/**
		 * 订单支付时间
		 */
		private String orderPayTime;

		/**
		 * 订单状态
		 */
		private String orderStatus;
		/**
		 * 还款状态
		 */
		private String repayStatus;
		/**
		 * 商品数量
		 */
		private String quantity;

		/**
		 * 商品信息
		 */
		private Object goodInfoList;

		/**
		 * 还款计划列表
		 */
		private List repayPlanList;
	}
}
