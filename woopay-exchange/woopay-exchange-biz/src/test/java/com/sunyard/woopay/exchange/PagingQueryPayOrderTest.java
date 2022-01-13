package com.sunyard.woopay.exchange;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.DateUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @ClassName: PagingQueryPayOrderTest
 * @Deescription: TODO
 * @Author: guangw.dang
 * @Date: 2022/1/7 14:00
 * @Version: V1.0
 **/
public class PagingQueryPayOrderTest {

	public static void main( String[] args ) {
		//本地测试环境
		String apiUrl = "http://localhost:8001/exchange/order/pay/paging/query";
		Map< String, Object > request = new HashMap<>( );

		//请求报文头
		request.put( "version" , "1.0" );
		request.put( "signType" , "NA" );
		request.put( "sign" , "11111" );
		request.put( "reqDate" , DateUtils.getDate() );
		request.put( "reqTime" , DateUtils.getTime() );
		request.put( "sourceType" , "M" );
		request.put( "sourceId" , "523578740114980864" );
		request.put( "transCode" , "2002" );

		//请求报文体
		Map < String, Object > bizContent = new HashMap <>( );
		bizContent.put( "userId" , "3b5b884183cd4a059f06854923def918" );
		bizContent.put( "merchantId" , "523578740114980864" );
		bizContent.put( "queryType" , "4" );
		bizContent.put( "pageNo" , "1" );
		bizContent.put( "pageSize" , "20" );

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
