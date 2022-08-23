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

package com.sunyard.woopay.service.message.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.kuye.chydan.service.message.dto.SignRuleDto;
import com.sunyard.woopay.service.message.entity.SignRule;

/**
 * @author wd
 * @program: woopay
 * @description: 签名业务实现
 * @date 2022-01-16 10:01:13
 * @Version 1.0
 */
public interface SignRuleService extends IService<SignRule> {

    String sign(SignRule signRule, String enventContent);

    Boolean validateSign(SignRuleDto signRule, String resultJson);
}
