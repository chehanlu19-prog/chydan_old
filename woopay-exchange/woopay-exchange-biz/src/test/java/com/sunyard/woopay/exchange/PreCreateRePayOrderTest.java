package com.sunyard.woopay.exchange;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.dto.SubRrecreateRepayOrderInfoDto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName: PagingQueryPayOrderTest
 * @Deescription: 还款订单预创建
 * @Author: guangw.dang
 * @Date: 2022/1/7 14:00
 * @Version: V1.0
 **/
public class PreCreateRePayOrderTest {

	public static void main( String[] args ) {
		//本地测试环境
		String apiUrl = "http://localhost:8001/exchange/order/repayment/precreate";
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
		bizContent.put( "outOrderId" , StringUtils.createId());
		bizContent.put( "bizChannel" , "03" );
		bizContent.put( "overTime" , "60" );
		bizContent.put( "customerId" , "3b5b884183cd4a059f06854923def918" );
		bizContent.put( "sumAmt" , "0.5" );
		bizContent.put( "subOrderSize" , "2" );

		Map < String, String > devcInfo = new HashMap <>( );
		devcInfo.put( "imei" , "111222" );
		devcInfo.put( "ip" , "www.devcInfo.com" );
		devcInfo.put( "gpsLongitude" , "N30" );
		devcInfo.put( "gpsLatitude" , "E80" );
		devcInfo.put( "deviceType" , "2" );
		devcInfo.put( "loginTime" , "2022=1-21 10:25:52" );
		devcInfo.put( "deviceName" , "手机" );
		devcInfo.put("networkType", "0" );
		bizContent.put( "devcInfo" , devcInfo);

		List<SubRrecreateRepayOrderInfoDto> subOrderList = new ArrayList<>();
		SubRrecreateRepayOrderInfoDto subRrecreateRepayOrderInfoDto = new SubRrecreateRepayOrderInfoDto();
		subRrecreateRepayOrderInfoDto.setRepayPlanId("528657962693033985");
		subOrderList.add(subRrecreateRepayOrderInfoDto);
		SubRrecreateRepayOrderInfoDto subRrecreateRepayOrderInfoDto1 = new SubRrecreateRepayOrderInfoDto();
		subRrecreateRepayOrderInfoDto1.setRepayPlanId("528657962693033985");
		subOrderList.add(subRrecreateRepayOrderInfoDto1);
		bizContent.put( "subOrderList" , subOrderList);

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
