package com.sunyard.woopay.service.message.tools;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.HttpTools;

/**
 * @author wd
 * @program: woopay
 * @description:
 * @date 2022-01-13 17:42:09
 * @Version 1.0
 */
public class Test {

	public static void main(String[] args) {

		String apiUrl = "http://localhost:9007/message/notify/sendNotify";

		JSONObject request = new JSONObject();
		request.put("eventId","EventId_00004");//支付结果通知测试


		JSONObject eventParam = new JSONObject();
		eventParam.put("address","17557289139");
		eventParam.put("signKey","");
		eventParam.put("encryptKey","");

		JSONObject signRSAParam = new JSONObject();
		signRSAParam.put("ourPriKey","sdfaf");
		signRSAParam.put("ourPubKey","sfasdfs");
		signRSAParam.put("receiverPubKey","dsfasfs");
		eventParam.put("signRSAParam",signRSAParam);
		JSONObject templateParam = new JSONObject();
		templateParam.put("brandName","耐克品牌旗舰店");
		templateParam.put("orderAmt","1.00");
		templateParam.put("nextDate","20220115");
		templateParam.put("homeAddr","www.baidu.com");
		eventParam.put("signRSAParam",templateParam);
		JSONObject wechatParam = new JSONObject();
		wechatParam.put("appId","43");
		wechatParam.put("openId","23423");
		wechatParam.put("secret","234");
		wechatParam.put("templateId","erw");
		eventParam.put("wechatParam",wechatParam);
		JSONObject content = new JSONObject();
//		content.put("a","1");
//		content.put("b","2");
		String eventContent = JSONObject.toJSONString(content);

		eventParam.put("templateParam",templateParam);

		request.put("eventParam",eventParam);
		request.put("eventContent",eventContent);

		String respMsg = HttpTools.doPost(apiUrl, request.toString());
		System.out.println("响应结果:" + respMsg);








	}
}
