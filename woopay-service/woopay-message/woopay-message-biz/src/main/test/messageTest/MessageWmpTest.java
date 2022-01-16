package messageTest;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.HttpTools;
import com.sunyard.woopay.common.core.util.JsonUtil;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 微信小程序通知测试
 * @date 2022-01-15 09:22:08
 * @Version 1.0
 */
public class MessageWmpTest {
	public static void main(String[] args) {
		String apiUrl = "http://localhost:9007/message/notify/sendNotify";

		Map<String, Object> request = new HashMap<>();
		//支付结果通知测试
		request.put("eventId","EventId_00001");


		Map<String, Object> eventParam = new HashMap<>();
		eventParam.put("address","https://api.weixin.qq.com/cgi-bin/message/subscribe/send");
		eventParam.put("signKey","");
		eventParam.put("encryptKey","");

		Map<String, Object> signRSAParam = new HashMap<>();
		signRSAParam.put("ourPriKey","");
		signRSAParam.put("ourPubKey","");
		signRSAParam.put("receiverPubKey","");
		eventParam.put("signRSAParam",signRSAParam);

		Map<String,Object> templateParam = new HashMap<>();

		JSONObject goodsInfo = new JSONObject();
		goodsInfo.put("value","保暖羽绒服");
		templateParam.put("goodsInfo",goodsInfo);

		JSONObject payAmt = new JSONObject();
		payAmt.put("value","￥2000.00");
		templateParam.put("payAmt",payAmt);

		JSONObject orderId = new JSONObject();
		orderId.put("value","594564654465465465465");
		templateParam.put("orderId",orderId);

		JSONObject orderAmt = new JSONObject();
		orderAmt.put("value","￥3000.00");
		templateParam.put("orderAmt",orderAmt);

		JSONObject goodsName = new JSONObject();
		goodsName.put("value","天鹅羽绒服");
		templateParam.put("goodsName",goodsName);


		eventParam.put("templateParam",templateParam);


		Map<String,Object> wechatParam = new HashMap<>();
		wechatParam.put("appId","wxd6c1b326a0ad386d");
		wechatParam.put("openId","gh_5b3a2d5c772b");
		wechatParam.put("secret","49ba5b5ed336e181be5ddf0e94a13354");
		wechatParam.put("templateId","EQ1zaeLVGyRl6rdoJIT3JFv1588q5ZHTiJRtW_C920U");

		eventParam.put("wechatParam",wechatParam);

		Map<String,Object> content = new HashMap<>();
		String eventContent = JSONObject.toJSONString(content);

		request.put("eventParam",eventParam);
		request.put("eventContent",eventContent);

		System.out.println("请求参数:" + JSON.toJSONString(request));
		String respMsg = HttpTools.doPost(apiUrl, JSONUtil.toJsonStr(request));
		System.out.println("响应结果:" + respMsg);
	}
}
