package com.sunyard.woopay.exchange;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.DateUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 退款测试
 * @date 2021-03-10 09:51:22
 * @Version 1.0
 */
public class RefundOrderTest {

	public static void main(String[] args) {
		String apiUrl = "http://localhost:8001/exchange/order/refund";
		Map< String, Object > request = new HashMap<>( );
		//请求报文头
		request.put( "version" , "1.0" );
		request.put( "signType" , "NA" );
		request.put( "sign" , "11111" );
		request.put( "reqDate" , DateUtils.getDate() );
		request.put( "reqTime" , DateUtils.getTime() );
		request.put( "sourceType" , "M" );
		request.put( "sourceId" , "shanghu_0001" );
		request.put( "transCode" , "2001" );

		//请求报文体
		Map < String, Object > bizContent = new HashMap <>( );
		bizContent.put( "source" , "01" );
		bizContent.put( "operatorId" , "1000001" );
		bizContent.put( "operatorName" , "xxxxxxxx" );
		bizContent.put( "orderId" , "519283276116918272" );
		bizContent.put( "outOrderId" , "13482397402349208" );
		bizContent.put( "outRfndOrdId" , "20211204000001" );
		bizContent.put( "notifyUrl" , "http://www.sunyard.com" );
		bizContent.put( "reason" , "因为想退款，所以就退款" );

		//组装后的报文
		request.put( "content" , bizContent );
		System.out.println( "请求信息:" + JSON.toJSONString( request ) );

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
