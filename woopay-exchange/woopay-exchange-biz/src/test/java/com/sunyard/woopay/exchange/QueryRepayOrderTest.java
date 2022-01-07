package com.sunyard.woopay.exchange;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.DateUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @Description 还款订单查询测试
 * @Author : zyf
 * @Date : 2021/11/23 18:26
 * @Version : 1.0
 */
public class QueryRepayOrderTest {

	public static void main( String[] args ) {
		//本地测试环境
		String apiUrl = "http://localhost:8001/exchange/order/repayment/query";
		Map < String, Object > request = new HashMap <>( );

		//请求报文头
		request.put( "version" , "1.0" );
		request.put( "signType" , "NA" );
		request.put( "sign" , "11111" );
		request.put( "reqDate" , DateUtils.getDate() );
		request.put( "reqTime" , DateUtils.getTime() );
		request.put( "sourceType" , "M" );
		request.put( "sourceId" , "shanghu_0001" );
		request.put( "transCode" , "2002" );

		//请求报文体
		Map < String, Object > bizContent = new HashMap <>( );
		bizContent.put( "orderId" , "519194082296201216" );

		//组装后的报文
		request.put( "bizContent" , JSON.toJSONString(bizContent) );
		System.out.println( "请求信息:" + JSON.toJSONString( request ) );

		//发送
		String respMsg = HttpTools.doPost( apiUrl , JSONUtil.toJsonStr(request));
		System.out.println( "返回消息:" + respMsg );
		JSONObject respJson = JSON.parseObject( respMsg );
		// 判断返回码
		if ( !"10000".equals( respJson.get( "code" ) ) ) {
			// 查看错误原因
			return;
		}

	}


}
