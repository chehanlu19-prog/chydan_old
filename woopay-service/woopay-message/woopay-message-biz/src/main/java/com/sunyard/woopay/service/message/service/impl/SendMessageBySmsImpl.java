package com.sunyard.woopay.service.message.service.impl;

import com.sunyard.woopay.common.core.util.HttpTools;
import com.sunyard.woopay.common.core.util.JsonUtil;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.message.dto.MessageNotify;
import com.sunyard.woopay.service.message.dto.MessageNotifyResult;
import com.sunyard.woopay.service.message.dto.SmsReqDto;
import com.sunyard.woopay.service.message.dto.SmsRespDto;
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



	@Override
	public MessageNotifyResult sendMessageByRoute(MessageNotify messageNotify) {
		MessageNotifyResult result = null;
		//1.组装短信发送请求参数
		SmsReqDto smsReqDto = pageSmsReqDto(messageNotify);
		//2.请求参数校验
		smsReqDto.validateParam();
		//3.发送短信
		String reqJson = JsonUtil.beanToJsonAsStr(smsReqDto);
		log.info("=====》发送短信请求信息：{}",reqJson);
		String resultStr = HttpTools.doPost(url,reqJson);
		log.info("=====》收到短信发送结果信息：{}",resultStr);
		SmsRespDto smsRespDto =  JsonUtil.jsonStrToBean(resultStr,SmsRespDto.class);
		if("200".equals(smsRespDto.getCode())){
			result = new MessageNotifyResult(true, "通知发送成功！");
		}else{
			result = new MessageNotifyResult(false, smsRespDto.getData().getMessage_info());
			log.error("通知消息短信发送失败，失败码：{}，失败原因：{}",smsRespDto.getCode(),smsRespDto,smsRespDto.getData().getMessage_info());
		}
		return sendMessageService.dealSendResult(result,messageNotify);
	}

	/**
	 * 组装发送短信请求参数
	 * @param messageNotify
	 * @return
	 */
	private SmsReqDto pageSmsReqDto(MessageNotify messageNotify) {
		SmsReqDto smsReqDto = new SmsReqDto();
		String content = StringUtils.dealTemplate(messageNotify.getMessageEvent().getSmsTemplate().getTemplateContent(),messageNotify.getEventParam().getTemplateParam());
		smsReqDto.setAppid(appid);
		smsReqDto.setAppkey(appkey);
		smsReqDto.setSignature_id(signature_id);
		smsReqDto.setDevelop_no(develop_no);
		smsReqDto.setContent(content);
		smsReqDto.setMobile(messageNotify.getNotifyTask().getDestination());
		return smsReqDto;
	}

}
