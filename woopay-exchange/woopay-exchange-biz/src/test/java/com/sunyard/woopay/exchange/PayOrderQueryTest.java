package com.sunyard.woopay.exchange;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 订单查询测试
 * @date 2021-03-10 15:12:53
 * @Version 1.0
 */
public class PayOrderQueryTest {
	public static void main(String[] args) {
		String apiUrl = "http://localhost:8083/trade/query";
//		String apiUrl = "http://122.224.86.99:8781/trade/query";
		Map< String, Object > request = new HashMap<>( );

		//最外层参数值
		Map < String, Object > bizContent = new HashMap <>( );

//		bizContent.put("reqOrdId","8888800000000000000004");//请求订单号
		bizContent.put( "payOrdId" , "535513839064580096" );//支付订单号
		bizContent.put( "sellerId" , "0000099" );//收款方用户号
//		bizContent.put( "mchOrdId" , "999999999999990004" );//商户请求订单号
//		bizContent.put( "mchPayOrdId" , "29027182177157121" );//商户支付订单号


		//最外层参数
		request.put( "reqDate" , "20210310" );
		request.put( "reqTime" , "111158" );
		request.put( "signType" , "RSA2" );
		request.put( "version" , "1.0" );
		request.put( "bizSysId" , "0001" );
		request.put( "transCode" , "0001" );
		request.put( "bizContent" , bizContent );
		System.out.println( "请求参数:" + JSONObject.toJSON(request) );
		String respMsg = HttpTools.doPost( apiUrl , JSON.toJSONString( request ) );
		System.out.println( "返回消息:" + respMsg );
		JSONObject respJson = JSON.parseObject( respMsg );
		System.out.println( "响应结果2:" + JSONObject.toJSON(respJson) );
		// 判断返回码
		if ( !"10000".equals( respJson.get( "code" ) ) ) {
			// 查看错误原因
			return;
		}
	}
}
