package com.sunyard.woopay.exchange;

/**
 * @author wd
 * @program: woopay
 * @description: 支付结果返回测试
 * @date 2021-04-19 09:17:03
 * @Version 1.0
 */
public class PayOrderResultTest {
	public static void main(String[] args) {

		String url = "http://localhost:6062/alipay/notify?" +
				"out_trade_no=41217093084905472&" +
				"trade_status=TRADE_SUCCESS&" +
				"passback_params=bizSysId%3D0001%26gateChnId%3DALIPAY&" +
				"gmt_payment=2021-04-11%2015:45:57&" +
				"trade_no=9999000011112222333";


	}
}
