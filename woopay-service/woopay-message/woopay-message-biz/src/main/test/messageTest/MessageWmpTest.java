package messageTest;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.HttpTools;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 微信小程序通知测试   获取access_token成功，通知到微信小程序失败，配置参数问题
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

		JSONObject tip = new JSONObject();
		tip.put("value","您有一笔待还款订单可以还款，请尽快支付");
		templateParam.put("thing12",tip);

		JSONObject payAmt = new JSONObject();
		payAmt.put("value","￥13.50");
		templateParam.put("amount1",payAmt);

		JSONObject goodsName = new JSONObject();
		goodsName.put("value","达利园小面包");
		templateParam.put("thing3",goodsName);

		JSONObject merchantName = new JSONObject();
		merchantName.put("value","上海酷椰科技有限公司");
		templateParam.put("thing9",merchantName);


		eventParam.put("templateParam",templateParam);


		Map<String,Object> wechatParam = new HashMap<>();
		wechatParam.put("appId","wx40bfc69c8f07ea78");
		wechatParam.put("openId","o1clR5Nrb95C1D-NXr55kSaxz268");
		wechatParam.put("secret","a7965622ccddc7163dd25bbe152aa167");
		wechatParam.put("templateId","CJVre4xqDhCpHJUDVcQa9PFj-xnoLI0kXReCcAXmo9o");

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
