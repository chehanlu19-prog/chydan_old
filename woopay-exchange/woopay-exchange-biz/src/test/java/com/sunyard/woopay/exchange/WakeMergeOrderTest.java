package com.sunyard.woopay.exchange;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 合单支付订单唤醒
 * @date 2021-03-08 13:48:01
 * @Version 1.0
 */
public class WakeMergeOrderTest {
	public static void main(String[] args) {
		String apiUrl = "http://122.224.86.99:8781/trade/merge/wakeOrder";
		Map< String, Object > request = new HashMap<>( );


		//1.合单支付
		Map < String, Object > orderInfo = new HashMap <>( );
		//最外层参数值
		Map < String, Object > bizContent = new HashMap <>( );

		List<Map < String, String >> subOrders = new ArrayList<>();
		Map < String, String > subOrder1 = new HashMap <>( );
		subOrder1.put("sellerId","0000099");
		subOrder1.put("mchOrdId", "mch_20210326165045");//商户请求订单号
		subOrder1.put("ordAmt","10");
		subOrder1.put("description","商品简单描述");
		subOrder1.put("remark","备注数据");

		Map < String, String > subOrder2 = new HashMap <>( );
		subOrder2.put("sellerId","0000088");
		subOrder2.put("mchOrdId","mch_20210326165045");//商户请求订单号
		subOrder2.put("ordAmt","20");
		subOrder2.put("description","商品简单描述");
		subOrder2.put("remark","备注数据");

		Map < String, String > subOrder3 = new HashMap <>( );
		subOrder3.put("sellerId","0000066");
		subOrder3.put("mchOrdId","mch_20210326165045");//商户请求订单号
		subOrder3.put("ordAmt","30");
		subOrder3.put("description","商品简单描述");
		subOrder3.put("remark","备注数据");

		Map < String, String > subOrder4 = new HashMap <>( );
		subOrder4.put("sellerId","0000055");
		subOrder4.put("mchOrdId","mch_20210326165045");//商户请求订单号
		subOrder4.put("ordAmt","40");
		subOrder4.put("description","商品简单描述");
		subOrder4.put("remark","备注数据");

		subOrders.add(subOrder1);
		subOrders.add(subOrder2);
		subOrders.add(subOrder3);
		subOrders.add(subOrder4);


		orderInfo.put( "subject" , "合单支付订单测试" );
		orderInfo.put( "totalAmt" , "100" );
		orderInfo.put( "subOrders" , subOrders);

		Map < String, String > payerInfoDto = new HashMap <>( );
		payerInfoDto.put("payerId","999999999");

		Map < String, String > sceneInfoDto = new HashMap<>( );
		sceneInfoDto.put( "bizType" , "A" );

		sceneInfoDto.put( "terminalType" , "B" );
		sceneInfoDto.put( "appType" , "01" );
		sceneInfoDto.put( "settleType" , "D" );
		sceneInfoDto.put( "terninalIp" , "172.16.16.101" );

		bizContent.put("reqOrdId","orderId_20210326165045");//请求订单号
		bizContent.put( "sceneInfoDto" , sceneInfoDto );
		bizContent.put( "orderInfo" , orderInfo );
		bizContent.put( "returnUrl" , "www.returnUrl.com" );
		bizContent.put( "quitUrl" , "www.quitUrl.com" );
		bizContent.put( "notifyUrl" , "www.notifyUrl.com" );
		bizContent.put("payerInfoDto",payerInfoDto);
		bizContent.put("overTime","30");

		request.put( "reqDate" , "20210308" );
		request.put( "reqTime" , "111158" );
		request.put( "signType" , "RSA2" );
		request.put( "version" , "1.0" );
		request.put( "bizSysId" , "0001" );
		request.put( "transCode" , "0001" );
		request.put( "bizContent" , bizContent );

		String respMsg = HttpTools.doPost( apiUrl , JSON.toJSONString( request ) );
		System.out.println( "返回消息:" + respMsg );
		JSONObject respJson = JSON.parseObject( respMsg );
		// 判断返回码
		if ( !"10000".equals( respJson.get( "code" ) ) ) {
			// 查看错误原因
			return;
		}
	}
}
