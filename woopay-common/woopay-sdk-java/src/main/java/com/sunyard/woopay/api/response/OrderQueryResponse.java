package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author wd
 * @program: woopay
 * @description: 订单查询响应参数
 * @date 2021-04-01 15:16:57
 * @Version 1.0
 */
@Data
public class OrderQueryResponse extends WoopayResponseContent {

	/**
	 * 请求订单号
	 */
	private String reqOrdId;

	/**
	 * 支付订单号
	 */
	private String payOrdId;

	/**
	 * 场景信息
	 */
	private SceneInfoDto sceneInfo;

	/**
	 * 订单信息
	 */
	private OrderInfoDto orderInfo;

	/**
	 * 付款方信息
	 */
	private PayerInfoDto payerInfo;

	@Data
	public static class SceneInfoDto{
		/**
		 * 业务类型 ONLINE-线上支付
		 */
		private String bizType;

		/**
		 * 终端类型
		 * PC-电脑
		 * MP-手机
		 * PAD-平板电脑
		 */
		private String terminalType;

		/**
		 * 应用类型
		 * 01-APP
		 * 02-公众号
		 * 03-小程序
		 * 04-生活号
		 * 05-网页
		 */
		private String appType;

		/**
		 * 结算类型
		 * D-担保交易(默认)
		 * C-即时到账
		 */
		private String settleType;

		/**
		 * 终端IP
		 */
		private String terninalIp;
	}

	@Data
	public static class OrderInfoDto{
		/**
		 * 订单标题
		 */
		private String subject;

		/**
		 * 订单总金额
		 */
		private BigDecimal totalAmt;

		/**
		 * 交易状态
		 */
		private String txnStatus;

		/**
		 * 已退款次数
		 */
		private int refCnt;

		/**
		 * 已退款金额
		 */
		private BigDecimal refAmt;

		/**
		 * 子订单信息数组
		 */
		private List<SubOrder> subOrders;

		@Data
		public static class SubOrder{
			/**
			 * 收款方用户号
			 */
			private String sellerId;

			/**
			 * 商户订单号
			 */
			private String mchOrdId;

			/**
			 * 商户订单金额
			 */
			private BigDecimal ordAmt;

			/**
			 * 商品描述信息
			 */
			private String description;

			/**
			 * 备注数据
			 */
			private String remark;

			/**
			 * 结算状态
			 */
			private String settleStatus;

			/**
			 * 商户退款次数
			 */
			private int mchRefCnt;

			/**
			 * 商户退款金额
			 */
			private BigDecimal mchRefAmt;
		}


	}

	@Data
	public static class PayerInfoDto{
		/**
		 * 付款方用户号
		 */
		private String payerId;
	}

}
