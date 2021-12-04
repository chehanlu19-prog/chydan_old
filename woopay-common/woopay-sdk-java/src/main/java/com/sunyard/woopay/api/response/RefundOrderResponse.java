package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @ClassName RefundOrderResponse
 * @PACKAGE_NAME: com.sunyard.woopay.api.response
 * @Description: 订单退款申请响应业务参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/2 18:31
 * @Version: V1.0
 */
@Data
public class RefundOrderResponse extends WoopayResponseContent {
	/**
	 * 外部退款订单号
	 */
	private String outRfndOrdId;

	/**
	 * 退款订单号
	 */
	private String rfndOrdId;

	/**
	 * 退款金额
	 */
	private BigDecimal rfndAmt;

	/**
	 * 订单状态
	 */
	private String orderStatus;
}
