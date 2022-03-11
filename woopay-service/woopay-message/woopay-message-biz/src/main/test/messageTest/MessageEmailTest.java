import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.HttpTools;

/**
 * @author wd
 * @program: 邮件通知测试
 * @date 2022-03-11 15:42:09
 * @Version 1.0
 */
public class MessageEmailTest {

	public static void main(String[] args) {

		String apiUrl = "http://localhost:9007/message/notify/sendNotify";

		JSONObject request = new JSONObject();
		//支付结果通知测试
		request.put("eventId","EventId_00011");


		JSONObject eventParam = new JSONObject();
		eventParam.put("address","");
		eventParam.put("eventType","2");

		JSONObject signRSAParam = new JSONObject();
		signRSAParam.put("ourPriKey","");
		signRSAParam.put("ourPubKey","");
		signRSAParam.put("receiverPubKey","");
		eventParam.put("signRSAParam",signRSAParam);
		JSONObject templateParam = new JSONObject();
//		templateParam.put("brandName","耐克品牌旗舰店");
//		templateParam.put("orderAmt","1.00");
//		templateParam.put("nextDate","20220115");
//		templateParam.put("homeAddr","www.baidu.com");
		eventParam.put("signRSAParam",templateParam);
		JSONObject wechatParam = new JSONObject();
//		wechatParam.put("appId","43");
//		wechatParam.put("openId","23423");
//		wechatParam.put("secret","234");
//		wechatParam.put("templateId","erw");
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
