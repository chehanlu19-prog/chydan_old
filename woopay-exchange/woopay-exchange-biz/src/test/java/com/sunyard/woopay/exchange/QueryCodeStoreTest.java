package com.sunyard.woopay.exchange;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.DateUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 二维码查询信息
 * @date 2021-03-10 15:12:53
 * @Version 1.0
 */
public class QueryCodeStoreTest {
	public static void main(String[] args) {
		String apiUrl = "http://localhost:8001/exchange/qr/query";
//		String apiUrl = "http://122.224.86.99:8781/trade/query";
		Map < String, Object > request = new HashMap <>( );

		//请求报文头
		request.put( "version" , "1.0" );
		request.put( "signType" , "NA" );
		request.put( "sign" , "11111" );
		request.put( "reqDate" , DateUtils.getDate() );
		request.put( "reqTime" , DateUtils.getTime() );
		request.put( "sourceType" , "M" );
		request.put( "sourceId" , "526466148728832000" );
		request.put( "transCode" , "2105" );

		//请求报文体
		Map < String, Object > bizContent = new HashMap <>( );
		bizContent.put( "codeId" , "123456" );

		//组装后的报文
		request.put( "bizContent" , JSON.toJSONString(bizContent) );
		System.out.println( "请求信息:" + JSON.toJSONString( request ) );

		//发送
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
