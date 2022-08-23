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
import com.kuye.chydan.service.message.dto.EncryptRuleDto;
import com.kuye.chydan.service.message.dto.SignRSAParam;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.message.enums.EncryptTypeEnum;
import com.sunyard.woopay.service.message.entity.EncryptRule;
import com.sunyard.woopay.service.message.exception.MessageNotifyException;
import com.sunyard.woopay.service.message.mapper.EncryptRuleMapper;
import com.sunyard.woopay.service.message.service.EncryptRuleService;
import com.sunyard.woopay.service.message.util.AesUtil;
import com.sunyard.woopay.service.message.util.Base64Util;
import com.sunyard.woopay.service.message.util.RSAUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

/**
 * @author wd
 * @program: woopay
 * @description: 加解密类型枚举
 * @date 2022-01-16 10:01:13
 * @Version 1.0
 */
@Service
public class EncryptRuleServiceImpl extends ServiceImpl<EncryptRuleMapper, EncryptRule> implements EncryptRuleService {

	/**
	 * 加密
	 * @param signRSAParam
	 * @param encryptRule
	 * @param contentJson
	 * @return
	 */
	@Override
	public String encryptReqParam(SignRSAParam signRSAParam, EncryptRule encryptRule, String contentJson) {
		if (encryptRule == null) {
			throw new MessageNotifyException("encryptRule_no_error", "加密规则未配置");
		}
		if (EncryptTypeEnum.NO_ENC.getCode().equals(encryptRule.getEncryptType())) {
			//无需加密
			return contentJson;
		}
		//校验加密规则配置是否正确完善
		EncryptRuleDto encryptRuleDto = new EncryptRuleDto();
		BeanUtils.copyProperties(encryptRule,encryptRuleDto);
		validateParamRule(encryptRuleDto, contentJson, "0",signRSAParam);
		//将报文内容转化为json对象
		JSONObject jsonObject = JSONUtil.parseObj(contentJson);
		//获取加密字段名
		String encryptColumn = encryptRule.getEncryptColumn();
		JSONObject lastObj = null;
		String last = null;
		//开始加密
		if (encryptColumn.contains(".")) {
			//加密字段不在json最外层
			String[] arr = encryptColumn.split("\\.");
			last = arr[arr.length - 1];
			lastObj = readLastObj(jsonObject, arr);
		} else {
			lastObj = jsonObject;
			last = encryptColumn;
		}
		//获取需要加密的字段值
		String oriEncryptValue = JSONUtil.toJsonStr(lastObj.get(last));
		//对加密字段值进行加密
		String encryptValue = encryptParamByEncryptType(oriEncryptValue, encryptRule.getEncryptType(),signRSAParam);
		//将加密字段值放回原json对象中
		lastObj.set(last, encryptValue);
		return JSONUtil.toJsonStr(jsonObject);
	}

	/**
	 * 获取json报文最后一层对象
	 * @param jsonObject
	 * @param arr
	 * @return
	 */
	private JSONObject readLastObj(JSONObject jsonObject, String[] arr) {
		JSONObject result = jsonObject;
		for (int i = 0; i < arr.length - 1; i++) {
			if (result.containsKey(arr[i])) {
				if (i < arr.length - 1) {
					//未到json报文指定目录层级
					result = result.getJSONObject(arr[i]);
				}
			} else {
				throw new MessageNotifyException("0001", "数据加解密出现异常！请检查加解密字段配置是否符合规范");
			}
		}
		return result;
	}

	private void validateParamRule(EncryptRuleDto encryptRule, String contentJson, String flag,SignRSAParam signRSAParam) {
		if (EncryptTypeEnum.get(encryptRule.getEncryptType()) == null) {
			throw new MessageNotifyException("encryptType_error", "加密类型配置有误");
		}
		if (StringUtils.isEmpty(contentJson) || !JSONUtil.isJson(contentJson)) {
			throw new MessageNotifyException("eventConten_error", "事件内容为空或格式不是json字符串");
		}
		if ("0".equals(flag)) {
			//加密字段配置校验
			if (StringUtils.isEmpty(encryptRule.getEncryptColumn())) {
				throw new MessageNotifyException("encryptColumn_no_error", "加密字段名不能为空");
			}
			if(EncryptTypeEnum.RSA.getCode().equals(encryptRule.getEncryptType())){
				if(signRSAParam == null || (signRSAParam!=null && StringUtils.isEmpty(signRSAParam.getOurPubKey()))){
					throw new MessageNotifyException("ourPublicKey_not_error","当为RSA加密时，公钥不能为空！");
				}
			}
		} else {
			//解密字段配置校验
			if (StringUtils.isEmpty(encryptRule.getDecryptColumn())) {
				throw new MessageNotifyException("decryptColumn_no_error", "解密字段名不能为空");
			}
			if(EncryptTypeEnum.RSA.getCode().equals(encryptRule.getEncryptType())){
				if(signRSAParam == null || (signRSAParam!=null && StringUtils.isEmpty(signRSAParam.getOurPriKey()))){
					throw new MessageNotifyException("ourPublicKey_not_error","当为RSA解密时，私钥不能为空！");
				}
			}
		}
	}

	/**
	 * 对字段值进行加密
	 * @param encryptData
	 * @param encryptType
	 * @param signRSAParam
	 * @return
	 */
	private String encryptParamByEncryptType(String encryptData, String encryptType,SignRSAParam signRSAParam) {
		try {
			if (EncryptTypeEnum.BASE64.getCode().equals(encryptType)) {
				//（2）BASE64加密
				encryptData = Base64Util.encode(encryptData);
			} else if (EncryptTypeEnum.AES.getCode().equals(encryptType)) {
				//（1）AES加密
				encryptData = AesUtil.encrypt(encryptData);
			} else if (EncryptTypeEnum.RSA.getCode().equals(encryptType)) {
				//（1）RSA加密
				encryptData = RSAUtil.encrypt(encryptData,signRSAParam.getOurPubKey());
			}
		} catch (Exception e) {
			throw new MessageNotifyException("encrypt_error", "加密异常！");
		}
		return encryptData;

	}

	/**
	 * 解密
	 * @param signRSAParam
	 * @param encryptRule
	 * @param resultJson
	 * @return
	 */
	@Override
	public String decryptRespParam(SignRSAParam signRSAParam,EncryptRuleDto encryptRule, String resultJson) {
		if (encryptRule == null) {
			throw new MessageNotifyException("encryptRule_no_error", "加密规则未配置");
		}
		if (EncryptTypeEnum.NO_ENC.getCode().equals(encryptRule.getEncryptType())) {
			//无需加密
			return resultJson;
		}
		//校验加密规则配置是否正确完善
		validateParamRule(encryptRule, resultJson, "1", signRSAParam);
		//将报文内容转化为json对象
		JSONObject jsonObject = JSONUtil.parseObj(resultJson);
		//获取解密字段名
		String decryptColumn = encryptRule.getDecryptColumn();
		JSONObject lastObj = null;
		String last = null;
		//开始加密
		if (decryptColumn.contains(".")) {
			//加密字段不在json最外层
			String[] arr = decryptColumn.split("\\.");
			last = arr[arr.length - 1];
			lastObj = readLastObj(jsonObject, arr);
		} else {
			lastObj = jsonObject;
			last = decryptColumn;
		}
		//获取需要解密的字段值
		String oriDecryptValue = JSONUtil.toJsonStr(lastObj.get(last));
		//对需要解密的字段值进行解密
		String decryptValue = decryptParamByEncryptType(oriDecryptValue,encryptRule.getEncryptType(),signRSAParam);
		//将加密字段值放回原json对象中
		lastObj.set(last, decryptValue);
		return JSONUtil.toJsonStr(jsonObject);
	}

	private String decryptParamByEncryptType(String oriDecryptValue, String encryptType,SignRSAParam signRSAParam) {
		try {
			if (EncryptTypeEnum.BASE64.getCode().equals(encryptType)) {
				//（2）BASE64解密
				oriDecryptValue = Base64Util.decode(oriDecryptValue);
			} else if (EncryptTypeEnum.AES.getCode().equals(encryptType)) {
				//（1）AES解密
				oriDecryptValue = AesUtil.decrypt(oriDecryptValue);
			} else if (EncryptTypeEnum.RSA.getCode().equals(encryptType)) {
				//（1）RSA解密
				oriDecryptValue = RSAUtil.decrypt(oriDecryptValue,signRSAParam.getOurPriKey());
			}
		} catch (Exception e) {
			throw new MessageNotifyException("decrypt_error", "解密异常！");
		}
		return oriDecryptValue;
	}


}
