package com.sunyard.woopay.service.channel.cpcn.controller;

import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.mq.servcie.RabbitService;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.channel.cpcn.config.MqExchangeConfig;
import com.sunyard.woopay.service.channel.cpcn.config.OrderNotifyQueueConfig;
import com.sunyard.woopay.service.channel.cpcn.dto.InteractionDto;
import com.sunyard.woopay.service.channel.cpcn.service.NotifyService;
import cpcn.institution.tools.util.Base64;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.w3c.dom.Document;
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
@RequestMapping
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
    @PostMapping("/cpcn/notify")
    public String notify(@RequestBody String request) throws Exception {

		log.info("接收到的json={}",request);
		String data[] = request.split("&");
		String msg = StringUtils.trim(data[1]);
		String sign = StringUtils.trim(data[4]);
		String signature = msg.substring(msg.indexOf("=")+1);
		String message = sign.substring(sign.indexOf("=")+1);
		message = URLDecoder.decode(message,"UTF-8");
		signature =URLDecoder.decode(signature,"UTF-8");
		//将JSON转为InteractionDto类
		InteractionDto interactionDto = new InteractionDto(message,signature);
		log.info("notify Message={}",interactionDto.getMessage());
		log.info("notify Signature={}",interactionDto.getSignature());
		//进行验签
		NoticeRequest noticeRequest = new NoticeRequest(interactionDto.getMessage(),interactionDto.getSignature());
		log.info("通知请求报文报文={}",noticeRequest.getPlainText());
		Document document = noticeRequest.getDocument();
		//发送通知
		NotifyService notifyService = notifyServiceMap.get(noticeRequest.getTxCode());
		if(notifyService == null){
			throw new RuntimeException("不支持该交易类型");
		}
		notifyService.execute(document);
		//返回响应信息
		return sendMessage();
    }

    @Inner(value = false)
    @RequestMapping("/test01")
    public void test01(@RequestBody String request) throws Exception {
        rabbitService.send(request, mqExchangeConfig.getExchangeName(), config.getRouteKey());
    }

	private String sendMessage() throws Exception {
		// 组装返回报文
		String resMessage = new NoticeResponse().getMessage();
		byte[] data = resMessage.getBytes("UTF-8");
		resMessage= new String(Base64.encode(data));
		String requestMessage = URLEncoder.encode(resMessage, "UTF-8");
		log.debug("notify response message=[{}]", requestMessage);
		// 生成发送报文
		return "message=" + requestMessage;
	}
}
