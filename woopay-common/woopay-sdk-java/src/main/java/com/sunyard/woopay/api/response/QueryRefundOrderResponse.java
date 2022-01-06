package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

import java.util.List;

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
public class QueryRefundOrderResponse extends WoopayResponseContent {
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
	private String createdTime;

	/**
	 * 用户实际已支付金额
	 */
	private String customerPayAmt;

	/**
	 * 用户实际已退款金额
	 */
	private String customerRefundedAmt;

	/**
	 * 商家退款金额
	 */
	private String applyAmt;

	/**
	 * 已完成商家退款金额
	 */
	private String refundedAmt;

	/**
	 * 退款完成时间
	 */
	private String finishedTime;

	/**
	 * 订单状态
	 */
	private String orderStatus;

	/**
	 * 账单日期
	 */
	private String billDate;
}
