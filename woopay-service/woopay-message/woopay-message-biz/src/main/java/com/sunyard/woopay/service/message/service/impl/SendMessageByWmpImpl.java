package com.sunyard.woopay.service.message.service.impl;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.HttpTools;
import com.sunyard.woopay.common.core.util.enums.RequestMethodEnum;
import com.sunyard.woopay.service.message.dto.MessageNotify;
import com.sunyard.woopay.service.message.dto.MessageNotifyResult;
import com.sunyard.woopay.service.message.exception.MessageNotifyException;
import com.sunyard.woopay.service.message.service.DataRuleService;
import com.sunyard.woopay.service.message.service.SendMessageByRouteService;
import com.sunyard.woopay.service.message.service.SendMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 微信小程序发送通知
 * @date 2022-01-11 19:51:15
 * @Version 1.0
 */
@Slf4j
@Service("SendMessageByRouteServiceWMP")
public class SendMessageByWmpImpl implements SendMessageByRouteService {

	@Autowired
	private SendMessageService sendMessageService;

	@Autowired
	private DataRuleService dataRuleService;

	@Value("${wechat.getAccessTokenUrl}")
	private String getAccessTokenUrl;

	@Override
	public MessageNotifyResult sendMessageByRoute(MessageNotify messageNotify) {
		MessageNotifyResult result = null;
		//组装微信小程序通知消息请求参数
		String sendJson = packageSendJson(messageNotify);
		//微信小程序将给小程序的请求参数放入事件内容中
		messageNotify.setEventContent(sendJson);
		log.info("=================》消息中心开始发送消息到小程序，发送的请求参数为：{}",sendJson);
		//发送小程序通知
		result = dataRuleService.sendMessageByDataRule(messageNotify,sendJson);
		log.info("=================》收到小程序返回消息中心的响应结果信息：{}",result.getReturnMessage());
		return sendMessageService.dealSendResult(result,messageNotify);
	}

	private String packageSendJson(MessageNotify messageNotify) {
		if(messageNotify.getEventParam() == null){
			throw new MessageNotifyException("eventParam_not_error","eventParam不能为空！");
		}
		if(messageNotify.getEventParam().getWechatParam() == null){
			throw new MessageNotifyException("wechatParam_not_error","wechatParam不能为空！");
		}
		String appid = messageNotify.getEventParam().getWechatParam().getAppId();
		String secret = messageNotify.getEventParam().getWechatParam().getSecret();
		String touser = messageNotify.getEventParam().getWechatParam().getOpenId();
		String templateId = messageNotify.getEventParam().getWechatParam().getTemplateId();
		String param = "grant_type=client_credential&appid="+appid+"&secret="+secret;
		//(1)通过特定接口获取访问小程序的凭证
		log.info("=================》向微信小程序获取access_token的请求参数为：【{}】", param);
		String getTokenResult = HttpTools.httpsRequest(getAccessTokenUrl, RequestMethodEnum.GET.getCode(),param);
		log.info("=================》收到微信获取access_token接口的返回的响应结果为：【{}】", getTokenResult);
		String access_token = "";
		if(JSONUtil.isJson(getTokenResult)){
			JSONObject obj = JSONUtil.parseObj(getTokenResult);
			if(obj.containsKey("access_token")){
				access_token = JSONUtil.parseObj(getTokenResult).get("access_token").toString();
			}else{
				log.error("向微信小程序获取access_token失败！错误码：{}，错误信息：{}",obj.get("errcode").toString(),obj.get("errmsg").toString());
				throw new MessageNotifyException(obj.get("errcode").toString(),obj.get("errmsg").toString());
			}
		}else{
			log.error("向微信小程序获取access_token出现未知异常！");
			throw new MessageNotifyException("getAccess_token_error","向微信小程序获取access_token出现未知异常");
		}
		Map<String,Object> reqObj = new HashMap<>();
		reqObj.put("access_token ",access_token);
		reqObj.put("touser",touser);
		reqObj.put("template_id",templateId);
		Map<String,Object> data = messageNotify.getEventParam().getTemplateParam();
		reqObj.put("data",data);
		return JSONUtil.toJsonStr(reqObj);
	}
}
