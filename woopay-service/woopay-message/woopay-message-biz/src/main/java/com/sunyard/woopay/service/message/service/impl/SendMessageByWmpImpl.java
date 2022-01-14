package com.sunyard.woopay.service.message.service.impl;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.HttpTools;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.message.dto.MessageNotify;
import com.sunyard.woopay.service.message.dto.MessageNotifyResult;
import com.sunyard.woopay.service.message.service.SendMessageByRouteService;
import com.sunyard.woopay.service.message.service.SendMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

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

	@Value("${wechat.getAccessTokenUrl}")
	private String getAccessTokenUrl;

	@Override
	public MessageNotifyResult sendMessageByRoute(MessageNotify messageNotify) {
		MessageNotifyResult result = null;
		try{
			//微信小程序
			String appid = messageNotify.getEventParam().getWechatParam().getAppId();
			String secret = messageNotify.getEventParam().getWechatParam().getSecret();
			String touser = messageNotify.getEventParam().getWechatParam().getOpenId();
			String templateId = messageNotify.getEventParam().getWechatParam().getTemplateId();
			String param  = "grant_type=client_credential&appid="+appid+"&secret="+secret;
			//(1)通过特定接口获取访问小程序的凭证
			String access_token = HttpTools.sendGet(getAccessTokenUrl,param);
			Map<String,Object> reqObj = new HashMap<>();
			reqObj.put("access_token ",access_token);
			reqObj.put("touser",touser);
			reqObj.put("template_id",templateId);
			Map<String,Object> data = deal(messageNotify.getEventParam().getTemplateParam());
			reqObj.put("data",data);
			reqObj.put("touser",touser);
			String sendJson = JSONUtil.toJsonStr(reqObj);
			//发送小程序通知
			String resultMessage = HttpTools.doPost(messageNotify.getMessageEvent().getEventDescription(),sendJson);
			//处理小程序返回结果通知
			if("0".equals(JSONUtil.parseObj(resultMessage).get("errCode").toString())){
				//小程序通知发送成功
				result = new MessageNotifyResult(true, "通知发送成功！");
			}else{
				result = new MessageNotifyResult(false, JSONUtil.parseObj(resultMessage).get("errMsg").toString());
				log.error("通知消息发送小程序失败，失败码：{}，失败原因：{}",JSONUtil.parseObj(resultMessage).get("errCode").toString(),JSONUtil.parseObj(resultMessage).get("errMsg").toString());
			}
		}catch (Exception e){
			result = new MessageNotifyResult(false, e.getMessage().substring(0,120));
			log.error("小程序通知消息发送失败，失败原因：{}",e.getMessage());
		}
		return sendMessageService.dealSendResult(result,messageNotify);
	}

	/**
	 * 处理小程序通知的模板参数内容
	 * @param templateParam
	 * @return
	 */
	private Map<String, Object> deal(Map<String, String> templateParam) {
		Map<String,Object> data = new HashMap<>();
		for(String key:templateParam.keySet()){
			data.put(key,JSONUtil.parseObj(templateParam.get(key)));
		}
		return data;
	}
}
