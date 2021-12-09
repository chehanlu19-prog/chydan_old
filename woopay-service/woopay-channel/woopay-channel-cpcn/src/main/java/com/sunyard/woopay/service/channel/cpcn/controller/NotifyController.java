package com.sunyard.woopay.service.channel.cpcn.controller;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.mq.servcie.RabbitService;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.channel.cpcn.config.MqExchangeConfig;
import com.sunyard.woopay.service.channel.cpcn.config.OrderNotifyQueueConfig;
import com.sunyard.woopay.service.channel.cpcn.dto.InteractionDto;
import com.sunyard.woopay.service.channel.cpcn.service.NotifyService;
import cpcn.institution.tools.util.Base64;
import cpcn.institution.tools.util.XmlUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.w3c.dom.Document;
import payment.api.notice.Notice4618Request;
import payment.api.notice.NoticeRequest;
import payment.api.notice.NoticeResponse;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.Map;

/**
 * @author wd
 * @program: epay
 * @description: 微信支付结果异步通知
 * @date 2021-04-21 09:57:41
 * @Version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/notice")
public class NotifyController {

    @Autowired
    private RabbitService rabbitService;

    @Autowired
    private OrderNotifyQueueConfig config;

    @Autowired
    private MqExchangeConfig mqExchangeConfig;

	@Autowired
	@Qualifier
	private Map<String, NotifyService> notifyServiceMap;

    /**
     * 接收通知
     * @param request
     * @return
     */
    @Inner(value = false)
    @RequestMapping("/notify")
    public String notify(@RequestBody String request) throws Exception {

		log.info("接收到的json={}",request);
		//将JSON转为InteractionDto类
		InteractionDto interactionDto = JSONUtil.toBean(request, InteractionDto.class);
		log.info("request Message={}",interactionDto.getMessage());
		log.info("request Signature={}",interactionDto.getSignature());
		//进行验签
		NoticeRequest noticeRequest = new NoticeRequest(interactionDto.getMessage(),interactionDto.getSignature());
		log.info("接收到的报文={}",noticeRequest.getPlainText());
		//发送通知
		NotifyService notifyService = notifyServiceMap.get(noticeRequest.getTxCode());
		if(notifyService == null){
			throw new RuntimeException("不支持该交易类型");
		}
		notifyService.execute(noticeRequest);
		//返回响应信息
		return sendMessage();
    }

    @Inner(value = false)
    @RequestMapping("/test01")
    public void test01(@RequestBody String request) throws Exception {
        rabbitService.send(request, mqExchangeConfig.getExchangeName(), config.getRouteKey());
    }

    //测试报文
    private String testPlainText = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"no\"?>\n" +
			"<Request version=\"2.1\">\n" +
			"<Head>\n" +
			"<TxCode>4618</TxCode>\n" +
			"</Head>\n" +
			"<Body>\n" +
			"<InstitutionID>oo7441</InstitutionID>\n" +
			"<SourceTxSN/>\n" +
			"<SourceTxCode>001</SourceTxCode>\n" +
			"<UserID/>\n" +
			"<UserType/>\n" +
			"<ParentUserID/>\n" +
			"<Status/>\n" +
			"<BindingStatus>10</BindingStatus>\n" +
			"<BankAccountNumber>1212312</BankAccountNumber>\n" +
			"<EAccountName>asda</EAccountName>\n" +
			"<EAccountNumber/>\n" +
			"<TransferChargeStatus/>\n" +
			"<BindingTxSN/>\n" +
			"<RejectImageType/>\n" +
			"<ResponseCode/>\n" +
			"<ResponseMessage/>\n" +
			"</Body>\n" +
			"</Request>";

	@Inner(value = false)
	@RequestMapping("/test")
    public String test(@RequestBody String request) throws Exception {
		log.info("接收到的json={}",request);
		//将JSON转为InteractionDto类
		InteractionDto interactionDto = JSONUtil.toBean(request, InteractionDto.class);
		String reqMessage = URLDecoder.decode(interactionDto.getMessage(),"UTF-8");
		String reqSignature = URLDecoder.decode(interactionDto.getSignature(),"UTF-8");
		log.info("request Message={}",reqMessage);
		log.info("request Signature={}",reqSignature);

		//跳过签名 测试使用
		String message = interactionDto.getMessage();
		if (message.contains(",")) {
			String[] respmsg = message.split(",");
			message = respmsg[0];
		}
		byte[] data = Base64.decode(message);
		String plainText = new String(data, "UTF-8");
		log.info("接收到的报文={}",testPlainText);
		Document document = XmlUtil.createDocument(testPlainText);
		String txCode = XmlUtil.getNodeText(document, "TxCode");
		log.info("TxCode={}",txCode);

		String testMsg = "PD94bWwgdmVyc2lvbj0iMS4wIiBlbmNvZGluZz0iVVRGLTgiIHN0YW5kYWxvbmU9Im5vIj8+CjxSZXNwb25zZT4KPEhlYWQ+CjxDb2RlPjIwMDA8L0NvZGU+CjxNZXNzYWdlPk9LLjwvTWVzc2FnZT4KPC9IZWFkPgo8Qm9keT4KPFVzZXJJRD5iYjwvVXNlcklEPgo8U3RhdHVzPjMwPC9TdGF0dXM+CjxQYXJlbnRVc2VySUQvPgo8QXZhaWxhYmxlVmVyaUNvdW50PjM8L0F2YWlsYWJsZVZlcmlDb3VudD4KPERlYWRMaW5lPjIwMjExMTI1PC9EZWFkTGluZT4KPFBheWVlVXNlcklELz4KPFBheWVlVXNlck5hbWUvPgo8UmVhbEJhbmtJRC8+CjxSZWFsQ2FyZFR5cGUvPgo8UmVzcG9uc2VDb2RlLz4KPFJlc3BvbnNlTWVzc2FnZS8+CjwvQm9keT4KPC9SZXNwb25zZT4=";
		String testSgn = "3045022100F8DBF8C2264D3624E6E695726189991825DC3B966BC2831E97E56302699497EB02204030B89EB2A8B84BE4C4BEAAE89CB28310BA2FA3B47D30CDF8BC390D7370E8DF";

		//进行验签
		//TxBaseResponse tx4616ResDto = new Tx4616Response(testMsg,testSgn);
		NoticeRequest noticeRequest = new NoticeRequest(reqMessage,reqSignature);
		log.info("接收到的报文={}",noticeRequest.getPlainText());

		//获取请求实体
		Notice4618Request notice4618Request = new Notice4618Request(document);
		log.info("接收到的参数实体={}",JSONUtil.toJsonStr(notice4618Request));

		//TODO 发送通知

		//返回响应信息
		return sendMessage();

	}

	private String sendMessage() throws Exception {
		// 组装返回报文
		String resMessage = new NoticeResponse().getMessage();
		byte[] data = resMessage.getBytes("UTF-8");
		resMessage= new String(Base64.encode(data));
		String requestMessage = URLEncoder.encode(resMessage, "UTF-8");
		log.debug("response message=[{}]", requestMessage);
		// 生成发送报文
		return "message=" + requestMessage;
	}
}
