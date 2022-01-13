package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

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
	 * 创建时间
	 */
	private String createdTime;
	/**
	 * 营销金额
	 */
	private String orderMktAmt;
	/**
	 * 订单状态
	 */
	private String orderStatus;
	/**
	 * 子订单条数
	 */
	private String subOrderSize;

}
