package com.sunyard.woopay.exchange;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.util.DateUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * @author wd
 * @program: woopay
 * @description: 模拟并发测试
 * @date 2021-04-02 09:47:26
 * @Version 1.0
 */
public class ConcurrentTest {

	public static void main(String[] args) {

		for (int i = 0; i < 100; i++) {
			int count = i;
			new Thread(new Runnable(){
				public void run(){
					String apiUrl = "http://localhost:8083/trade/general/firstCreate";
					String requestJson = pageContent(count);
					System.out.println(Thread.currentThread().getName());
					System.out.println( "第   " + count +"  次请求客户端的请求信息:" + requestJson );
					String respMsg = HttpTools.doPost( apiUrl , requestJson );
					System.out.println("第   " + count +"  次请求客户端的返回消息:" + respMsg );
				}
			}).start();
		}
	}


	private static String pageContent(int amt){
		String transAmt = String.valueOf(amt);
		Map< String, Object > request = new HashMap<>( );

		//1.普通支付
		//最外层参数值
		Map < String, Object > bizContent = new HashMap <>( );

		Map < String, String > generalOrderInfoDto = new HashMap <>( );
		String mchOrdId = "mch_"+ UUID.randomUUID();
		generalOrderInfoDto.put( "mchOrdId" , mchOrdId );//商户请求订单号
		generalOrderInfoDto.put( "subject" , "普通支付订单测试" );
		generalOrderInfoDto.put( "description" , "测试" );
		generalOrderInfoDto.put( "totalAmt" , transAmt);
		generalOrderInfoDto.put( "sellerId" , "147258369" );
		generalOrderInfoDto.put( "remark" , "测试备注" );

		Map < String, String > payerInfoDto = new HashMap <>( );
		payerInfoDto.put("payerId","999999999");

		Map < String, String > sceneInfoDto = new HashMap <>( );
		/**
		 * 业务类型：
		 * A-线上支付
		 * B-线下支付
		 */
		sceneInfoDto.put( "bizType" , "A" );
		/**
		 * 终端类型:
		 * A - PC
		 * B - 手机
		 * C - 平板
		 */
		sceneInfoDto.put( "terminalType" , "B" );
		/**
		 * 应用类型：
		 * 01-APP
		 * 02-公众号
		 * 03-小程序
		 * 04-生活号
		 * 05-网页
		 * 06-H5 （手机端网页）
		 */
		sceneInfoDto.put( "appType" , "01" );
		/**
		 * 结算类型：
		 * D- 担保交易(默认)
		 * C- 即时到账
		 */
		sceneInfoDto.put( "settleType" , "D" );
		sceneInfoDto.put( "terninalIp" , "172.16.16.101" );

		String orderId = "orderId_"+UUID.randomUUID();
		System.out.println("====================>当前请求的订单号为："+orderId);
		bizContent.put("reqOrdId",orderId);//主单请求订单号
		bizContent.put( "sceneInfoDto" , sceneInfoDto );
		bizContent.put( "generalOrderInfoDto" , generalOrderInfoDto );
		bizContent.put( "returnUrl" , "www.returnUrl.com" );
		bizContent.put( "quitUrl" , "www.quitUrl.com" );
		bizContent.put( "notifyUrl" , "www.notifyUrl.com" );
		bizContent.put("payerInfoDto",payerInfoDto);
		bizContent.put("overTime","50");

		String reqDate = DateUtils.getDate();
		request.put( "reqDate" , reqDate );

		String reqTime = DateUtils.getTime();
		request.put( "reqTime" , reqTime );
		request.put( "signType" , "RSA2" );
		request.put( "version" , "1.0" );
		request.put( "bizSysId" , "0001" );
		request.put( "transCode" , "0001" );
		request.put( "bizContent" , bizContent );

		return JSON.toJSONString( request );
	}
}
