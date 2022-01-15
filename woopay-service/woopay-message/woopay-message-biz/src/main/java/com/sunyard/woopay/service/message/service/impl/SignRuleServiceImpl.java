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

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.service.message.entity.MessageEvent;
import com.sunyard.woopay.service.message.entity.SignRule;
import com.sunyard.woopay.service.message.mapper.SignRuleMapper;
import com.sunyard.woopay.service.message.service.SignRuleService;
import org.springframework.stereotype.Service;

/**
 * 签名规则
 *
 * @author pigx code generator
 * @date 2022-01-10 08:59:58
 */
@Service
public class SignRuleServiceImpl extends ServiceImpl<SignRuleMapper, SignRule> implements SignRuleService {

	/**
	 * 校验是否需要签名
	 * @param messageEvent
	 * @return
	 */
	@Override
	public Boolean validateSign(MessageEvent messageEvent) {
		Boolean isSign = false;
		if(messageEvent.getSignRule() !=null && !"0".equals(messageEvent.getSignRule().getSignType())){
			isSign = true;
		}
		return isSign;
	}
}
