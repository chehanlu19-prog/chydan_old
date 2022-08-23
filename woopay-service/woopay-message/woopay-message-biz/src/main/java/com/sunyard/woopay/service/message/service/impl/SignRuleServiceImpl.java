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
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kuye.chydan.service.message.dto.SignKeys;
import com.kuye.chydan.service.message.dto.SignRuleDto;
import com.sunyard.woopay.common.core.annotation.SignField;
import com.sunyard.woopay.common.core.util.AnnotationUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.message.entity.SignRule;
import com.sunyard.woopay.service.message.enums.SignRuleEnum;
import com.sunyard.woopay.service.message.exception.MessageNotifyException;
import com.sunyard.woopay.service.message.mapper.SignRuleMapper;
import com.sunyard.woopay.service.message.service.SignRuleService;
import com.sunyard.woopay.service.message.service.SignService;
import com.sunyard.woopay.service.message.tool.SignServiceFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 签名业务实现
 * @date 2022-01-16 10:01:13
 * @Version 1.0
 */
@Slf4j
@Service
public class SignRuleServiceImpl extends ServiceImpl<SignRuleMapper, SignRule> implements SignRuleService {

	@Autowired
	private SignServiceFactory signServiceFactory;

	/**
	 * 签名
	 * @param signRule
	 * @param enventContent
	 * @return
	 */
	@Override
	public String sign(SignRule signRule, String enventContent) {
		//需要签名
		if(!SignRuleEnum.NO_SIGN.getCode().equals(signRule.getSignRule())){
			if(signRule == null){
				throw new MessageNotifyException("signRule_no_error","签名规则未配置");
			}
			if(SignRuleEnum.NO_SIGN.getCode().equals(signRule.getSignRule()) || SignRuleEnum.SIGN_RESP.getCode().equals(signRule.getSignRule())){
				//无需签名或只对响应结果进行签名
				return enventContent;
			}
			//签名相关配置参数校验
			SignRuleDto signRuleDto = new SignRuleDto();
			BeanUtils.copyProperties(signRule,signRuleDto);
			validateParam(signRuleDto,enventContent);
			//获取对应签名实现类
			SignService signService = SignServiceFactory.getService(signRuleDto.getSignType());
			//json字符串转化为map
			Map<String,String> contentMap = JSON.parseObject(enventContent,Map.class);
			SignKeys signKeys = pageSignKeys(signRuleDto);
			// 签名
			String sign = signService.sign(contentMap,signKeys);
			//将签名放入签名字段
			contentMap.put(signRuleDto.getSignColumn(),sign);
			log.info("签名密文为:{}", sign);
			enventContent = JSONUtil.toJsonStr(contentMap);
		}
		return enventContent;
	}

	/**
	 * 组装签名密钥
	 * @param signRule
	 * @return
	 */
	private SignKeys pageSignKeys(SignRuleDto signRule) {
		SignKeys signKeys = new SignKeys();
		signKeys.setKey(signRule.getSignKey());
		signKeys.setOrderRule(signRule.getOrderRule());
		signKeys.setSignColumn(signRule.getSignColumn());
		return signKeys;
	}


	/**
	 * 参数校验
	 * @param signRule
	 * @param enventContent
	 * @return
	 */
	private void validateParam(SignRuleDto signRule, String enventContent) {
		if(SignRuleEnum.get(signRule.getSignRule())==null){
			throw new MessageNotifyException("signRule_error","签名规则字段配置有误");
		}
		if(StringUtils.isEmpty(enventContent) || !JSONUtil.isJson(enventContent)){
			throw new MessageNotifyException("eventConten_error","事件内容为空或格式不是json字符串");
		}
		if(StringUtils.isEmpty(signRule.getSignColumn())){
			throw new MessageNotifyException("signColumn_no_error","签名字段名不能为空");
		}
	}

	/**
	 * 验签
	 * @param signRule
	 * @param resultJson
	 * @return
	 */
	@Override
	public Boolean validateSign(SignRuleDto signRule, String resultJson) {
		if(SignRuleEnum.NO_SIGN.getCode().equals(signRule.getSignRule()) || SignRuleEnum.SIGN_REQ.getCode().equals(signRule.getSignRule())){
			//无需签名或只对请求参数进行签名
			return true;
		}
		//需要签名
		if(!SignRuleEnum.NO_SIGN.getCode().equals(signRule.getSignRule())){
			//签名相关配置参数校验
			validateParam(signRule,resultJson);
			//获取对应签名实现类
			SignService signService = SignServiceFactory.getService(signRule.getSignType());
			//组装密钥参数
			SignKeys signKeys = pageSignKeys(signRule);
			//将响应结果转化为json对象
			JSONObject resultObj = JSONUtil.parseObj(resultJson);
			//json字符串转化为map
			Map<String,String> resultMap = JSON.parseObject(resultJson,Map.class);
			// 验签结果
			return signService.validateSign(AnnotationUtils.read(resultMap, SignField.class),resultObj.get(signRule.getSignColumn()).toString(), signKeys);
		}
		return true;
	}
}
