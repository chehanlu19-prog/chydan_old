package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName QueryRepayOrderResponse
 * @PACKAGE_NAME: com.sunyard.woopay.api.response
 * @Description: 还款订单查询响应业务参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/3 17:08
 * @Version: V1.0
 */
@Data
public class QueryRepayOrderResponse extends WoopayResponseContent {

	/**
	 * 外部订单号
	 */
	private String outOrderId;

	/**
	 * 平台订单号
	 */
	private String orderId;

	/**
	 * 业务渠道
	 */
	private String bizChannel;

	/**
	 * 业务场景
	 */
	private String bizScenes;

	/**
	 * ip及其他设备信息
	 */
	private Object devcInfo;

	/**
	 * 返回地址
	 */
	private String returnUrl;

	/**
	 * 中断地址
	 */
	private String quitUrl;

	/**
	 * 通知地址
	 */
	private String notifyUrl;

	/**
	 * 客户编号
	 */
	private String customerId;

	/**
	 * 客户名称
	 */
	private String customerName;

	/**
	 * 订单信息
	 */
	private QueryRepayOrderRespOrderInfoDto orderInfo;

	@Data
	public static class QueryRepayOrderRespOrderInfoDto{
		/**
		 * 订单标题
		 */
		private String subject;

		/**
		 * 订单总金额
		 */
		private BigDecimal sumAmt;

		/**
		 * 子订单条数
		 */
		private int num;

		/**
		 * 订单创建时间
		 */
		private String createdTime;

		/**
		 * 订单状态
		 */
		private String orderStatus;

		/**
		 * 子订单列表
		 */
		private List<SubQueryRepayOrderInfoDto> subOrderList;
	}

	@Data
	public static class SubQueryRepayOrderInfoDto{
		/**
		 * 外部子订单号
		 */
		private String subOutOrdId;

		/**
		 * 平台子订单号
		 */
		private String subOrderId;

		/**
		 * 资方编号
		 */
		private String funderId;

		/**
		 * 资方名称
		 */
		private String funderName;

		/**
		 * 订单金额
		 */
		private BigDecimal amt;

		/**
		 * 商品描述
		 */
		private String description;

		/**
		 * 还款原订单号
		 */
		private String oriOrderId;

		/**
		 * 借据号
		 */
		private String iouId;

		/**
		 * 还款计划编号
		 */
		private String repayPlanId;
	}
}
