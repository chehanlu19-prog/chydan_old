/*
 *    Copyright (c) 2018-2025, woopay All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice,
 * this list of conditions and the following disclaimer.
 * Redistributions in binary form must reproduce the above copyright
 * notice, this list of conditions and the following disclaimer in the
 * documentation and/or other materials provided with the distribution.
 * Neither the name of the pig4cloud.com developer nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 * Author: woopay
 */
package com.sunyard.woopay.service.message.service.impl;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.util.HttpTools;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.message.constant.enums.JudgeTyoeEnum;
import com.sunyard.woopay.service.message.dto.MessageNotify;
import com.sunyard.woopay.service.message.dto.MessageNotifyResult;
import com.sunyard.woopay.service.message.entity.DataRule;
import com.sunyard.woopay.service.message.exception.MessageNotifyException;
import com.sunyard.woopay.service.message.mapper.DataRuleMapper;
import com.sunyard.woopay.service.message.service.DataRuleService;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentProducer;
import org.apache.http.entity.EntityTemplate;
import org.apache.http.impl.client.DefaultHttpClient;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;

/**
 * 数据规则
 *
 * @author pigx code generator
 * @date 2022-01-10 08:59:58
 */
@Slf4j
@Service
public class DataRuleServiceImpl extends ServiceImpl<DataRuleMapper, DataRule> implements DataRuleService {

	@Override
	public MessageNotifyResult sendMessageByDataRule(MessageNotify messageNotify, String reqContent){
		MessageNotifyResult result = null;
		try {
			String url = messageNotify.getEventParam().getAddress();
			// 判断是否正常收到应答，判定成功的方式: 0-通讯 1-返回值
			if (JudgeTyoeEnum.STATUS_CODE.getCode().equals(messageNotify.getMessageEvent().getDataRule().getJudgeType())) {
				//根据状态码判断响应结果
				HttpClient client = new DefaultHttpClient();
				HttpPost post = new HttpPost(url);
				ContentProducer cp = new ContentProducer() {
					@Override
					public void writeTo(OutputStream outstream) throws IOException {
						Writer writer = new OutputStreamWriter(outstream, "UTF-8");
						writer.write(reqContent);
						writer.flush();
					}
				};
				post.setEntity(new EntityTemplate(cp));
				HttpResponse response = client.execute(post);
				int statusCode = response.getStatusLine().getStatusCode();

				if (200 <= statusCode && statusCode < 300) {
					//通讯成功
					log.info("=====》消息中心发送通知到地址为：【{}】 的请求信息：{}",url, reqContent);
					result = new MessageNotifyResult(true, "消息发送成功！");
				} else {
					//通讯失败
					log.info("=====》收到地址为：【{}】 的通知响应结果状态码为：{}", url,statusCode);
					result =new MessageNotifyResult(true, "消息发送失败！");
				}
			} else if (JudgeTyoeEnum.RETURN_CODE.getCode().equals(messageNotify.getMessageEvent().getDataRule().getJudgeType())) {
				log.info("=====》消息中心发送通知到地址为：【{}】的请求信息：{}",url, reqContent);
				String resultStr = HttpTools.doPost(url, reqContent);
				log.info("=====》收到地址为：【{}】的通知响应结果信息：{}", url,resultStr);
				if (StringUtils.isEmpty(resultStr)) {
					throw new MessageNotifyException("send_no_result", "接收方接收消息后无响应结果");
				}
				//根据返回值判断响应结果，即返回字段为空
				if (StringUtils.isEmpty(messageNotify.getMessageEvent().getDataRule().getRespDataKey())) {
					//如果应答数据key为空,即直接返回响应结果
					if (resultStr.equals(messageNotify.getMessageEvent().getDataRule().getRespDataValue())) {
						//返回成功
						result = new MessageNotifyResult(true,resultStr);
					}else{
						result = new MessageNotifyResult(false,resultStr);
					}
				} else {
					//如果应答数据key不为空,即返回响应结果为json字符串
					if (JSONUtil.isJson(resultStr)) {
						JSONObject resultJsonObj = JSONUtil.parseObj(resultStr);
						//如果返回字段对应的返回值与数据规则中配置的一致，则返回成功
						if (resultJsonObj.containsKey(messageNotify.getMessageEvent().getDataRule().getRespDataKey()) &&
								String.valueOf(resultJsonObj.get(messageNotify.getMessageEvent().getDataRule().getRespDataKey())).equals(messageNotify.getMessageEvent().getDataRule().getRespDataValue())) {
							//返回成功
							result = new MessageNotifyResult(true, resultStr);
						}else{
							result = new MessageNotifyResult(false,resultStr);
						}
					}else{
						result = new MessageNotifyResult(false,resultStr);
					}
				}
				log.info("返回信息:{}", resultStr);
			}
		}catch (Exception e){
			log.error("根据数据规则发送消息出现未知异常！异常原因：{}",e.getMessage());
			result = new MessageNotifyResult(false, "消息通知发送失败！失败原因："+e.getMessage());
		}finally {
			messageNotify.setReqContent(reqContent);
			messageNotify.setRespContent(result.getReturnMessage());
		}
		return result;
	}

}
