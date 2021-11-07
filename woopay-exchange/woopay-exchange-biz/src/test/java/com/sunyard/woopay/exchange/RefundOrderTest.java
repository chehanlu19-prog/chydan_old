package com.sunyard.woopay.exchange;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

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
		//公网访问测试环境：
		String apiUrl = "http://122.224.86.99:8781/trade/refund";
//		String apiUrl = "http://localhost:8083/trade/refund";
		Map< String, Object > request = new HashMap <>( );

		//最外层参数值
		Map < String, Object > bizContent = new HashMap <>( );

		bizContent.put("reqRefOrdId","refund00000000000000001");//请求退款订单号
		bizContent.put( "sellerId" , "147258369" );//收款方用户号
		bizContent.put( "mchOrdId" , "mch_20210415092633" );//商户订单号
//		bizContent.put( "mchPayOrdId" , "29027182177157121" );//商户支付订单号
		bizContent.put( "reason" , "无理由" );//退款原因
		bizContent.put("refAmt","0.1");//退款金额

		//最外层参数
		request.put( "reqDate" , "20210308" );
		request.put( "reqTime" , "111158" );
		request.put( "signType" , "RSA2" );
		request.put( "version" , "1.0" );
		request.put( "bizSysId" , "0001" );
		request.put( "transCode" , "0001" );
		request.put( "bizContent" , bizContent );
		System.out.println( "请求参数:" + JSONObject.toJSON(request) );
		String respMsg = HttpTools.doPost( apiUrl , JSON.toJSONString( request ) );
		System.out.println( "响应结果:" + respMsg );
		JSONObject respJson = JSON.parseObject( respMsg );
		System.out.println( "响应结果:" + JSONObject.toJSON(respJson) );
		// 判断返回码
		if ( !"10000".equals( respJson.get( "code" ) ) ) {
			// 查看错误原因
			return;
		}
	}
}
