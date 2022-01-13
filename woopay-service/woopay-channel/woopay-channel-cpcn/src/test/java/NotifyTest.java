import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.mq.servcie.RabbitService;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.cpcn.config.MqExchangeConfig;
import com.sunyard.woopay.service.channel.cpcn.config.OrderNotifyQueueConfig;
import com.sunyard.woopay.service.channel.cpcn.service.NotifyService;
import com.sunyard.woopay.service.channel.cpcn.tools.PageMessageTool;
import com.sunyard.woopay.service.channel.dto.notify.PayNotifyDto;
import cpcn.institution.tools.util.Base64;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;
import payment.api.notice.NoticeResponse;

import java.util.Date;
import java.util.Map;

/**
 * @ClassName: notify
 * @Deescription: TODO
 * @Author: guangw.dang
 * @Date: 2021/12/22 14:40
 * @Version: V1.0
 **/
@Slf4j
@Component
@SpringBootTest(classes = WoopayChannelCpcnApplication.class)
public class NotifyTest {

	@Autowired
	private RabbitService rabbitService;

	@Autowired
	private OrderNotifyQueueConfig config;

	@Autowired
	private MqExchangeConfig mqExchangeConfig;

	@Autowired
	@Qualifier
	private Map<String, NotifyService> notifyServiceMap;

	@Test
	public void noticeTest() throws Exception {
		String message = "encryptSN=&\n" +
				"signature=304402203FFDD6BF0D11340E38058F542389CF56496BD801251D0859271C97F386954F8D02200EE4CEA05140729B3A6C45D97330461A8680D1600307BCD223D24BFC816F87CB\n" +
				"&digitalEnvelope=\n" +
				"&isDgEnv=NO\n" +
				"&message=PD94bWwgdmVyc2lvbj0iMS4wIiBlbmNvZGluZz0iVVRGLTgiIHN0YW5kYWxvbmU9Im5vIj8%2BCjxSZXF1ZXN0Pgo8SGVhZD4KPFR4Q29kZT41MDE4PC9UeENvZGU%2BCjwvSGVhZD4KPEJvZHk%2BCjxJbnN0aXR1dGlvbklEPjAwNzQ0MTwvSW5zdGl0dXRpb25JRD4KPE9yZGVyTm8%2BMjExMjIyMTE1NTE2ODQ4NDc5NTE4NDA2MzwvT3JkZXJObz4KPFR4U04%2BNTI2MDA0Nzk4NjY3ODgyNDk2PC9UeFNOPgo8QW1vdW50PjUwMDA8L0Ftb3VudD4KPEF2YWlsYWJsZVNwbGl0QW1vdW50PjA8L0F2YWlsYWJsZVNwbGl0QW1vdW50Pgo8U3RhdHVzPjMwPC9TdGF0dXM%2BCjxQYXltZW50V2F5PjgwPC9QYXltZW50V2F5Pgo8UVJQYXltZW50VHlwZT4zMTwvUVJQYXltZW50VHlwZT4KPFFSUGF5bWVudFdheT41MTwvUVJQYXltZW50V2F5Pgo8QmFua1RyYWNlTm8%2BNDIwMDAwMTMwMDIwMjExMjIyOTY3MDc3NjkyODwvQmFua1RyYWNlTm8%2BCjxFeHBpcmVUaW1lPjIwMjExMjIyMTIwNTE2ODM5PC9FeHBpcmVUaW1lPgo8UGF5ZWVVc2VySUQ%2BNTIzNTg3MDUxOTUwNDQwNDQ5PC9QYXllZVVzZXJJRD4KPFBheWVlQWNjb3VudE51bWJlcj41MDAwNzQ0MTAwMDIzOTkzNTwvUGF5ZWVBY2NvdW50TnVtYmVyPgo8U3ViT3BlbklELz4KPFBheUFtb3VudD41MDAwPC9QYXlBbW91bnQ%2BCjxTdXBwbGVtZW50UmVnaW9uLz4KPEFjdHVhbENhcmRUeXBlPjQwPC9BY3R1YWxDYXJkVHlwZT4KPFBheWVySUQ%2BbzFjbFI1THRWQ1I2QzVHdFFQbkFSYTVPT3NjQTwvUGF5ZXJJRD4KPFBheWVlVXNlckZlZT4wPC9QYXllZVVzZXJGZWU%2BCjxQYXllclVzZXJGZWU%2BMDwvUGF5ZXJVc2VyRmVlPgo8UmVzcG9uc2VUaW1lPjIwMjExMjIyMTE1NTMwODIwPC9SZXNwb25zZVRpbWU%2BCjxSZXNwb25zZUNvZGU%2BU1VDQ0VTUzwvUmVzcG9uc2VDb2RlPgo8UmVzcG9uc2VNZXNzYWdlPuaUr%2BS7mOaIkOWKnzwvUmVzcG9uc2VNZXNzYWdlPgo8VHJhY2VObz40MjAwMDAxMzAwMjAyMTEyMjI5NjcwNzc2OTI4PC9UcmFjZU5vPgo8QXBwbHlDb2RlTk8vPgo8QWN0dWFsUGF5VHlwZS8%2BCjxVZElELz4KPC9Cb2R5Pgo8L1JlcXVlc3Q%2B\n" +
				"&signAlgorithm=SM3withSM2\n" +
				"&signSN=1278988040";
		String data[] = message.split("&");
		String post = HttpUtil.post("http://106.14.167.185/cpcn/notify", message);
		System.out.println(post);
//		if (ArrayUtil.isEmpty(data) || data.length < 2) {
//			throw new RuntimeException("CPCN response data format is incorrect!!");
//		}
//		String msg = StringUtils.trim(data[1]);
//		String sign = StringUtils.trim(data[4]);
//		System.out.println("signature="+msg.substring(msg.indexOf("=")+1));
//		System.out.println("message="+sign.substring(sign.indexOf("=")+1));
//		String signature = msg.substring(msg.indexOf("=")+1);
//		String messager = sign.substring(sign.indexOf("=")+1);
//		messager = URLDecoder.decode(messager,"UTF-8");
//		signature =URLDecoder.decode(signature,"UTF-8");
//
//		InteractionDto interactionDto = new InteractionDto(messager,signature);
//		log.info("notify Message={}",interactionDto.getMessage());
//		log.info("notify Signature={}",interactionDto.getSignature());
//		//进行验签
//		NoticeRequest noticeRequest = new NoticeRequest(interactionDto.getMessage(),interactionDto.getSignature());
//		log.info("通知请求报文报文={}",noticeRequest.getPlainText());
//		Document document = noticeRequest.getDocument();
//		//发送通知
//		NotifyService notifyService = notifyServiceMap.get(noticeRequest.getTxCode());
//		if(notifyService == null){
//			throw new RuntimeException("不支持该交易类型");
//		}
//		notifyService.execute(document);
	}

	@Test
	public void sendMessage() throws Exception {
		// 组装返回报文
		String resMessage = new NoticeResponse().getMessage();
		byte[] data = resMessage.getBytes("UTF-8");
		resMessage= new String(Base64.encode(data));
//		String requestMessage = URLEncoder.encode(resMessage, "UTF-8");
		log.debug("notify response message=[{}]", resMessage);
		// 生成发送报文
		System.out.println(resMessage);
	}

	@Test
	public void sendRepayMessage() throws Exception {
		PayNotifyDto payNotifyDto = new PayNotifyDto();
		payNotifyDto.setTxSN("534044626814763008");
		payNotifyDto.setOrderNo("534031636560347136");
		payNotifyDto.setAmount("25");
		payNotifyDto.setStatus("30");
		payNotifyDto.setPaymentWay("80");
		payNotifyDto.setPayeeUserFee("25");
		payNotifyDto.setPayerUserFee("25");
		payNotifyDto.setResponseTime(String.valueOf(new Date()));
		payNotifyDto.setResponseCode("2000");
		payNotifyDto.setResponseMessage("OK.");
		String message = JSONUtil.toJsonStr(payNotifyDto);
		//组装队列消息
		String messageDto = new PageMessageTool().pageMessageDto(message);
		log.info("发送通知json数据={}",messageDto);
		//发送通知消息
		rabbitService.send(messageDto, mqExchangeConfig.getExchangeName(), config.getRouteKey());
	}
}
