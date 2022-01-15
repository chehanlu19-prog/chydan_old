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
import com.baomidou.mybatisplus.core.toolkit.AES;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.exception.ApiException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sign.util.RsaUtils;
import com.sunyard.woopay.service.message.entity.EncryptRule;
import com.sunyard.woopay.service.message.entity.MessageEvent;
import com.sunyard.woopay.service.message.exception.MessageNotifyException;
import com.sunyard.woopay.service.message.mapper.EncryptRuleMapper;
import com.sunyard.woopay.service.message.service.EncryptRuleService;
import org.springframework.stereotype.Service;

import java.security.interfaces.RSAPublicKey;
import java.util.Base64;

/**
 * 加密规则
 *
 * @author pigx code generator
 * @date 2022-01-10 08:59:58
 */
@Service
public class EncryptRuleServiceImpl extends ServiceImpl<EncryptRuleMapper, EncryptRule> implements EncryptRuleService {

	/**
	 * 报文是否加密校验
	 * @param messageEvent
	 * @return
	 */
	@Override
	public Boolean validateEncrypt(MessageEvent messageEvent) {
		Boolean isEncrypt = false;
		if(messageEvent.getEncryptRule() !=null && !"0".equals(messageEvent.getEncryptRule().getEncryptType())){
			isEncrypt = true;
		}
		return isEncrypt;
	}


	/**
	 * 报文加密
	 * @param jsonObject
	 * @param encryptRule
	 * @param encryptKey
	 * @return
	 */
	@Override
	public String encrypt(JSONObject jsonObject, EncryptRule encryptRule, String encryptKey) {
		if(StringUtils.isEmpty(encryptKey)){
			throw new MessageNotifyException("encryptKey_no_error","加密字段不能为空");
		}
		//判断加密字段在消息内容的json中的层级结构：加密字段的传输规则：a.b.c
		if(encryptKey.contains(".")){
			String [] arr = encryptKey.split(".");
			for(int i=0;i<arr.length;i++){
				if(jsonObject.containsKey(arr[i].trim())){
					if(i<arr.length-1){
						jsonObject = JSONUtil.parseObj(jsonObject.get(arr[i]));
					}else{
						encryptKey = arr[arr.length-1];
						//找到加密的目标字段
						String encryptValue= jsonObject.get(encryptKey).toString();
						//对加密字段进行加密
						encryptValue = encryptParam(encryptValue,encryptRule.getEncryptType());
						//将加密字段值放回原json对象中
						jsonObject.set(arr[arr.length-1],encryptValue);
					}
				}else {
					throw new MessageNotifyException("0001","数据加密出现异常！请检查加密字段是否符合规范");
				}
			}
		}else{
			//消息内容为一层结构，则可直接找到加密的目标字段值
			String encryptValue = JSONUtil.toJsonStr(jsonObject.get(encryptKey));
			encryptValue = encryptParam(encryptValue,encryptRule.getEncryptType());
			//将加密字段值放回原json对象中
			jsonObject.set(encryptKey,encryptValue);
		}
		return JSONUtil.toJsonStr(jsonObject);
	}






	/**
	 * 对指定字段值进行加密
	 * @param encryptData  待加密值
	 * @param encryptType  加密类型
	 */
	private String encryptParam(String encryptData, String encryptType) {
		try {
			if("1".equals(encryptType)){
				//（2）BASE64加密
				encryptData = Base64.getEncoder().encodeToString(encryptData.getBytes("UTF-8"));
			}else if("2".equals(encryptType)){
				//（1）AES加密
				encryptData = AES.encrypt(encryptData,"AES");
			}else if("3".equals(encryptType)){
				//（1）RSA加密
				encryptData = RsaUtils.encryptByPublicKey(encryptData, RsaUtils.getPublicKey("RSA"));
			}
		}catch (Exception e){
			throw new MessageNotifyException("00021","加密异常！");
		}
		return encryptData;

	}
}
