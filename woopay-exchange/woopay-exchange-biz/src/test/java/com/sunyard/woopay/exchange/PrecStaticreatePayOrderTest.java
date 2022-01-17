package com.sunyard.woopay.exchange;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.exchange.dto.CustHstCspInfo;
import com.sunyard.woopay.exchange.dto.GoodInfo;
import com.sunyard.woopay.exchange.dto.MbrInfo;
import com.sunyard.woopay.exchange.dto.MerchantRemarkDto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description 支付订单预创建测试
 * @Author : zyf
 * @Date : 2021/11/23 18:26
 * @Version : 1.0
 */
public class PrecStaticreatePayOrderTest {

	public static void main( String[] args ) {
		//公网访问测试环境：
//		String apiUrl = "http://122.224.86.99:8781/trade/general/firstCreate";
		//办公网访问测试环境：
		String apiUrl = "http://47.103.34.255:9100/exchange/order/static/precreate";
		//本地测试环境
//		String apiUrl = "http://localhost:8001/exchange/order/static/precreate";
		Map < String, Object > request = new HashMap <>( );

		//请求报文头
		request.put( "version" , "1.0" );
		request.put( "signType" , "NA" );
		request.put( "sign" , "11111" );
		request.put( "reqDate" , DateUtils.getDate() );
		request.put( "reqTime" , DateUtils.getTime() );
		request.put( "sourceType" , "M" );
		request.put( "sourceId" , "523578740114980864" );
		request.put( "transCode" , "2105" );

		//请求报文体
		Map < String, Object > bizContent = new HashMap <>( );
		bizContent.put( "outOrderId" , "outOrderId_"+DateUtils.getDateTime() );
		bizContent.put( "bizChannel" , "01" );
		bizContent.put( "bizScenes" , "03" );

		//设备信息
		Map < String, String > devcInfo = new HashMap <>( );
		devcInfo.put( "imei" , "111222" );
		devcInfo.put( "ip" , "www.devcInfo.com" );
		devcInfo.put( "gpsLongitude" , "N30" );
		devcInfo.put( "gpsLatitude" , "E80" );
		devcInfo.put( "deviceType" , "2" );
		devcInfo.put( "deviceName" , "手机" );
		devcInfo.put("networkType", "0" );
		bizContent.put( "devcInfo" , devcInfo);

//		bizContent.put( "returnUrl" , "www.returnUrl.com" );//返回地址
//		bizContent.put( "quitUrl" , "www.quitUrl.com" );//中断地址
//		bizContent.put( "notifyUrl" , "www.notifyUrl.com" );//通知地址
//		bizContent.put( "overTime" , "60" );//支付超时时间

		//客户编号
		bizContent.put("customerId","d5b9bee8384645329665561ba21fc866");
		//订单信息
		Map < String, String > orderInfoDto = new HashMap <>( );
		orderInfoDto.put( "subject" , "subject-test" );
		orderInfoDto.put( "merchantId" , "523578740114980864" );
//		orderInfoDto.put( "inAcctNo" , "zhangbu_01" );
		orderInfoDto.put( "sumAmt" , "1.00" );
//		orderInfoDto.put( "disableStg" , "0" );
		bizContent.put( "orderInfo" , orderInfoDto );

		List<GoodInfo> goodInfoList = new ArrayList<>();
		GoodInfo goodInfo = new GoodInfo();
		goodInfo.setMrchntName("10");
		goodInfo.setGoodName("商品一");
		goodInfo.setGoodDesc("描述一");
		goodInfo.setGoodPrice("300.00");
		goodInfoList.add(goodInfo);
		GoodInfo goodInfo1 = new GoodInfo();
		goodInfo1.setMrchntName("品牌二");
		goodInfo1.setGoodName("商品二");
		goodInfo1.setGoodDesc("描述二");
		goodInfo1.setGoodPrice("1.00");
		goodInfoList.add(goodInfo1);
		bizContent.put( "goodInfoList" , goodInfoList );

		MerchantRemarkDto merchantRemarkDto = new MerchantRemarkDto();
		CustHstCspInfo custHstCspInfo = new CustHstCspInfo();
		custHstCspInfo.setIsExistHisTrans("0");
		custHstCspInfo.setLastCspTime("20201010 100000");
		custHstCspInfo.setLastCspMode("1");
		custHstCspInfo.setAnnCspCnt("5");
		merchantRemarkDto.setCustHstCspInfo(custHstCspInfo);
		MbrInfo mbrInfo = new MbrInfo();
		mbrInfo.setMbrId("00001");
		mbrInfo.setMbrPhn("13988888888");
		mbrInfo.setMbrRegTime("20221201 120000");
		mbrInfo.setMbrLastActTime("20221201 120000");
		merchantRemarkDto.setMbrInfo(mbrInfo);
		bizContent.put("merchantRemark",merchantRemarkDto);

		//场景信息
		Map < String, String > scenesInfoDto = new HashMap <>( );
		scenesInfoDto.put( "storeId" , "mendian_001" );
//		scenesInfoDto.put( "storeName" , "store001" );
		bizContent.put( "scenesInfo" , scenesInfoDto );

		//推广信息
		Map < String, String > prominfo = new HashMap <>( );
		prominfo.put("staffId","123456");
//		bizContent.put( "promotionInfo" , prominfo);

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
