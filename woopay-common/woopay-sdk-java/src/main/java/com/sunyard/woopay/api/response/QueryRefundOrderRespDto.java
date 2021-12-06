package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * @ClassName QueryRefundOrderRespDto
 * @PACKAGE_NAME: com.sunyard.woopay.api.response
 * @Description: 退款订单查询响应业务参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/2 19:40
 * @Version: V1.0
 */
@Data
public class QueryRefundOrderRespDto extends WoopayResponseContent {
	/**
	 * 外部退款订单号
	 */
	private String outRfndOrdId;

	/**
	 * 平台退款订单号
	 */
	private String rfndOrdId;

	/**
	 * 来源
	 */
	private String source;

	/**
	 * 操作者编号
	 */
	private String operatorId;

	/**
	 * 操作者名称
	 */
	private String operatorName;

	/**
	 * 退款原因
	 */
	private String reason;

	/**
	 * 退款订单创建时间
	 */
	private LocalDateTime createdTime;

	/**
	 * 申请退款金额
	 */
	private BigDecimal applyAmt;

	/**
	 * 已完成退款金额
	 */
	private BigDecimal refundedAmt;

	/**
	 * 订单状态
	 */
	private String orderStatus;

	/**
	 * 退款明细信息
	 */
	private QueryPayOrderRespOrderInfoDto orderInfoDto;

	/**
	 * 借据号
	 */
	private List<Map<String, Object>> rfndDetailList;
	@Data
	public static class QueryPayOrderRespOrderInfoDto{
		/**
		 * 订单标题
		 */
		private String subject;

		/**
		 * 订单总金额
		 */
		private BigDecimal sumAmt;

		/**
		 * 订单应付金额
		 */
		private BigDecimal orderPayAmt;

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

		/**
		 * 订单状态
		 */
		private String orderStatus;

		/**
		 * 订单创建时间
		 */
		private LocalDateTime createdTime;
	}
}
