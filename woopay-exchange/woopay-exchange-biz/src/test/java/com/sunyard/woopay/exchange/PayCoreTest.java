package com.sunyard.woopay.exchange;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.DateUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @Description 普通支付测试
 * @Author : diao.w
 * @Date : 2021/1/29 16:44
 * @Version : 1.0
 */
public class PayCoreTest {

	public static void main( String[] args ) {
		//公网访问测试环境：
		String apiUrl = "http://122.224.86.99:8781/trade/general/firstCreate";
		//办公网访问测试环境：
//		String apiUrl = "http://172.16.0.170:8083/trade/general/firstCreate";
		//本地测试环境
//		String apiUrl = "http://localhost:8083/trade/general/firstCreate";
		Map < String, Object > request = new HashMap <>( );


		//1.普通支付
		//最外层参数值
		Map < String, Object > bizContent = new HashMap <>( );

		Map < String, String > generalOrderInfoDto = new HashMap <>( );
		String mchOrdId = "mch_"+DateUtils.getDateTime();
		generalOrderInfoDto.put( "mchOrdId" , mchOrdId );//商户请求订单号
		generalOrderInfoDto.put( "subject" , "普通支付订单测试" );
		generalOrderInfoDto.put( "description" , "测试" );
		generalOrderInfoDto.put( "totalAmt" , "999.99" );
		generalOrderInfoDto.put( "sellerId" , "888880000004" );
		generalOrderInfoDto.put( "remark" , "测试备注" );

		Map < String, String > payerInfoDto = new HashMap <>( );
		payerInfoDto.put("payerId","88888000000004");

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

		String orderId = "orderId_"+DateUtils.getDateTime();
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
		request.put( "transCode" , "TS0001" );
		request.put("sign","11111");
		request.put( "bizContent" , bizContent );
		System.out.println( "请求信息:" + JSON.toJSONString( request ) );

		String respMsg = HttpTools.doPost( apiUrl , JSON.toJSONString( request ) );
		System.out.println( "返回消息:" + respMsg );
		JSONObject respJson = JSON.parseObject( respMsg );
		// 判断返回码
		if ( !"10000".equals( respJson.get( "code" ) ) ) {
			// 查看错误原因
			return;
		}
		// 验证签名
//		boolean verifyResult = ApiSignTools.verify(respJson);
//		System.out.println("验签结果:" + verifyResult);
		// 判断业务结果
//		JSONObject respBiz = respJson.getJSONObject( "bizContent" );
//		if ( "S".equals( respBiz.get( "result" ) ) ) {
//			// 业务成功
//		}

	}


}
