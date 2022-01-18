package messageTest;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.util.HttpTools;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: http通知测试  通过
 * @date 2022-01-17 09:16:43
 * @Version 1.0
 */
public class HttpMessageTest {

	public static void main(String[] args) {
		String apiUrl = "http://localhost:9007/message/notify/sendNotify";

		Map<String, Object> request = new HashMap<>();
		//支付结果通知测试
		request.put("eventId","EventId_00005");


		Map<String, Object> eventParam = new HashMap<>();
		eventParam.put("address","https://chaidan-minapp-api.hzyunlin.com/api/front/coupon/restoration");

		Map<String, Object> signRSAParam = new HashMap<>();
		signRSAParam.put("ourPriKey","");
		signRSAParam.put("ourPubKey","");
		signRSAParam.put("receiverPubKey","");
		eventParam.put("signRSAParam",signRSAParam);

		Map<String,Object> templateParam = new HashMap<>();

		eventParam.put("templateParam",templateParam);


		Map<String,Object> wechatParam = new HashMap<>();

		eventParam.put("wechatParam",wechatParam);

		//组装json报文
		Map<String,Object> content = new HashMap<>();
		Map<String,Object> bizData = new HashMap<>();
		bizData.put("orderId","123");
		bizData.put("customerId","343434");

		content.put("appKey","YUNLIN_XINYADA");
		content.put("timestamp","1641522658019");
		content.put("sign","");
		content.put("bizData",JSON.toJSONString(bizData));
		String eventContent = JSON.toJSONString(content);

		request.put("eventParam",eventParam);
		request.put("eventContent",eventContent);

		System.out.println("请求参数:" + JSON.toJSONString(request));
		String respMsg = HttpTools.doPost(apiUrl, JSONUtil.toJsonStr(request));
		System.out.println("响应结果:" + respMsg);
	}

}
