package com.sunyard.woopay.service.message.service.impl;

import com.kuye.chydan.service.message.dto.MessageNotifyDto;
import com.kuye.chydan.service.message.dto.MessageNotifyResult;
import com.kuye.chydan.service.message.dto.SmsReqDto;
import com.sunyard.woopay.common.core.util.JsonUtil;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.message.service.DataRuleService;
import com.sunyard.woopay.service.message.service.SendMessageByRouteService;
import com.sunyard.woopay.service.message.service.SendMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;


/**
 * @author wd
 * @program: woopay
 * @description: 短信发送通知
 * @date 2022-01-11 19:44:03
 * @Version 1.0
 */
@Slf4j
@Service("SendMessageByRouteServiceSMS")
public class SendMessageBySmsImpl implements SendMessageByRouteService {

	@Autowired
	private SendMessageService sendMessageService;

	@Value("${sms.industry.url}")
	private String url;

	@Value("${sms.industry.appid}")
	private String appid;

	@Value("${sms.industry.appkey}")
	private String appkey;

	@Value("${sms.industry.signature_id}")
	private String signature_id;

	@Value("${sms.industry.develop_no}")
	private String develop_no;

	@Autowired
	private DataRuleService dataRuleService;


	@Override
	public MessageNotifyResult sendMessageByRoute(MessageNotifyDto messageNotify) {
		MessageNotifyResult result = null;
		//1.组装短信发送请求参数
		SmsReqDto smsReqDto = pageSmsReqDto(messageNotify);
		//2.请求参数校验
//		smsReqDto.validateParam();
		//3.发送短信
		String reqJson = JsonUtil.beanToJsonAsStr(smsReqDto);
		//短信通知将发向短信平台的请求参数放置到事件内容中
		messageNotify.setEventContent(reqJson);
		//通知目标地址临时修改为指定配置地址
		messageNotify.getEventParam().setAddress(url);
		log.info("=====》发送短信平台进行发短信通知给手机号为【{}】的请求信息：{}",messageNotify.getNotifyTask().getDestination(),reqJson);
		result = dataRuleService.sendMessageByDataRule(messageNotify,reqJson);
		String resultStr = result.getReturnMessage();
		log.info("=====》收到短信平台的响应结果信息：{}",resultStr);
		return sendMessageService.dealSendResult(result,messageNotify);
	}

	/**
	 * 组装发送短信请求参数
	 * @param messageNotify
	 * @return
	 */
	private SmsReqDto pageSmsReqDto(MessageNotifyDto messageNotify) {
		SmsReqDto smsReqDto = new SmsReqDto();
		String content = StringUtils.dealTemplate(messageNotify.getMessageEvent().getSmsTemplate().getTemplateContent(),messageNotify.getEventParam().getTemplateParam());
		smsReqDto.setAppid(appid);
		smsReqDto.setAppkey(appkey);
		smsReqDto.setSignature_id(signature_id);
		smsReqDto.setDevelop_no(develop_no);
		smsReqDto.setContent(content);
		smsReqDto.setMobile(messageNotify.getNotifyTask().getDestination());
		//记录短信发送的内容
		messageNotify.getNotifyTask().setContent(content);
		return smsReqDto;
	}

}
