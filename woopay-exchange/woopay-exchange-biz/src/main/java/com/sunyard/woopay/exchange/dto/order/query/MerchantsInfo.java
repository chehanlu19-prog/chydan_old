package com.sunyard.woopay.exchange.dto.order.query;

import lombok.Data;

/**
 * @author taoye
 * @version 1.0
 * @desc  商户信息
 * @date 2022/8/18 13:51
 */
@Data
public class MerchantsInfo {

	/**
	 *商户号
	 */
	private	String merchantId;

	/**
	 *商户名称
	 */
	private	String merchantName;

	/**
	 *商家小程序id
	 */
	private	String appId;
}
