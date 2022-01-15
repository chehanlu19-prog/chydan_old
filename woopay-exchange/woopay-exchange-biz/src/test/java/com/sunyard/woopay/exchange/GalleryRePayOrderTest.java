package com.sunyard.woopay.exchange;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.DateUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @ClassName: PagingQueryPayOrderTest
 * @Deescription: 还款通道下单
 * @Author: guangw.dang
 * @Date: 2022/1/7 14:00
 * @Version: V1.0
 **/
public class GalleryRePayOrderTest {

	public static void main( String[] args ) {
		//本地测试环境
		String apiUrl = "http://localhost:8001/exchange/order/repayment/pay";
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
		bizContent.put( "outOrderId" , "e5a132739b4a4174aa53c4e84e3419f4");
		bizContent.put( "payAmt" , "0.25" );
		bizContent.put( "payMethId" , "00" );
		bizContent.put( "customerId" , "3b5b884183cd4a059f06854923def918" );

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
