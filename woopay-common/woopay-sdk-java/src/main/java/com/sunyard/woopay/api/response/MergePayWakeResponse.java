package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 合单支付订单唤醒响应结果
 * @date 2021-03-31 16:37:17
 * @Version 1.0
 */
@Data
public class MergePayWakeResponse extends WoopayResponseContent {

	/**
	 * 请求订单号
	 */
	private String reqOrdId;
	/**
	 * 支付订单号
	 */
	private String payOrdId;
	/**
	 * 收银台链接
	 */
	private String cashierUrl;
}
