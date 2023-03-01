package com.sunyard.woopay.service.message.service.util;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.HttpTools;
import com.sunyard.woopay.common.core.util.enums.RequestMethodEnum;
import com.sunyard.woopay.service.message.dto.MessageNotify;
import com.sunyard.woopay.service.message.exception.MessageNotifyException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 特殊报文组装工具类
 * @date 2022-01-19 10:02:51
 * @Version 1.0
 */
@Slf4j
@Service
public class JsonDealUtil {

	@Value("${wechat.getAccessTokenUrl}")
	private  String getAccessTokenUrl;

	@Value("${wechat.jumpPageUrl}")
	private  String getJumpPageUrl;

	@Value("${wechat.orderDetailUrl}")
	private  String orderDetailUrl;

	@Value("${wechat.queryIncomeUrl}")
	private  String queryIncomeUrl;

	@Value("${wechat.miniprogramState}")
	private  String miniprogramState;

	public Map<String,String> packageSendJson(MessageNotify messageNotify) {
		Map<String,String> packageMap = new HashMap<>();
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
		log.info("=================》向微信获取access_token的请求参数为：【{}】", param);
		packageMap.put("getTokenReqContent",param);
		String getTokenResult = HttpTools.httpsRequest(getAccessTokenUrl, RequestMethodEnum.GET.getCode(),param);
		packageMap.put("getTokenRespContent",getTokenResult);
		log.info("=================》收到微信获取access_token接口的返回的响应结果为：【{}】", getTokenResult);
		String access_token = "";
		if(JSONUtil.isJson(getTokenResult)){
			JSONObject obj = JSONUtil.parseObj(getTokenResult);
			if(obj.containsKey("access_token")){
				access_token = JSONUtil.parseObj(getTokenResult).get("access_token").toString();
			}else{
				log.error("向微信获取access_token失败！错误码：{}，错误信息：{}",obj.get("errcode").toString(),obj.get("errmsg").toString());
				throw new MessageNotifyException(obj.get("errcode").toString(),obj.get("errmsg").toString());
			}
		}else{
			log.error("向微信获取access_token出现未知异常！");
			throw new MessageNotifyException("getAccess_token_error","向微信获取access_token出现未知异常");
		}
		//更新请求路径
		String address = messageNotify.getEventParam().getAddress()+"?access_token="+access_token;
		messageNotify.getEventParam().setAddress(address);
		Map<String,Object> reqObj = new HashMap<>();
//		reqObj.put("access_token ",access_token);
		reqObj.put("touser",touser);
		reqObj.put("template_id",templateId);
		Map<String,Object> data = messageNotify.getEventParam().getTemplateParam();
		reqObj.put("data",data);
		reqObj.put("miniprogram_state",miniprogramState);
		if("EventId_00056".equals(messageNotify.getMessageEvent().getEventId())){
			String orderId=messageNotify.getEventParam().getTemplateParam().get("orderId").toString();
			reqObj.put("page",orderDetailUrl+orderId);
		}else if("EventId_00001".equals(messageNotify.getMessageEvent().getEventId()) ||
				"EventId_00035".equals(messageNotify.getMessageEvent().getEventId())){
			String acctBookId=messageNotify.getEventParam().getTemplateParam().get("accountBookId").toString();
			reqObj.put("page",getJumpPageUrl+"?accountBookId="+acctBookId);
		}else if("EventId_00062".equals(messageNotify.getMessageEvent().getEventId())){
			reqObj.put("page",queryIncomeUrl);
		}else {
			reqObj.put("page",getJumpPageUrl);
		}
		packageMap.put("sendMessageReqContent",JSONUtil.toJsonStr(reqObj));
		return packageMap;
	}
}
