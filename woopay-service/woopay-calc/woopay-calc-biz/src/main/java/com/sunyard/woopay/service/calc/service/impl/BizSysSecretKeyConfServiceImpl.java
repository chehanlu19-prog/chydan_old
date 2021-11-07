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
package com.sunyard.woopay.service.calc.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.data.resolver.ParamResolver;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.calc.entity.BizSysSecretKeyConf;
import com.sunyard.woopay.service.calc.mapper.BizSysSecretKeyConfMapper;
import com.sunyard.woopay.service.calc.service.BizSysSecretKeyConfService;
import com.sunyard.woopay.service.calc.util.CharacterUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 业务系统证书密钥配置表
 *
 * @author zhangxin
 * @date 2020-12-21 10:08:35
 */
@Service
public class BizSysSecretKeyConfServiceImpl extends ServiceImpl<BizSysSecretKeyConfMapper, BizSysSecretKeyConf> implements BizSysSecretKeyConfService {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Override
    public boolean save(BizSysSecretKeyConf entity) {
        // 生成主键
        String id = sequence.nextNo();
        entity.setId(id);
        entity.setStatus(ParamResolver.getStr("SECRET_STATUS"));
        // 创建时间
        entity.setCrtTime(LocalDateTime.now());
        entity.setUpdTime(LocalDateTime.now());
        //模拟生成公私钥或者密钥
        entity.setOurPriKey(CharacterUtils.getRandomString());
        entity.setOurPubKey(CharacterUtils.getRandomString());
        if (entity.getSignType() == "C") {
            entity.setEncryKey(CharacterUtils.getRandomString());
        } else if (entity.getSignType() == "A" || entity.getSignType() == "B") {
            entity.setBizPriKey(CharacterUtils.getRandomString());
            entity.setBizPubKey(CharacterUtils.getRandomString());
        } else {
            return false;
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(BizSysSecretKeyConf entity) {
        // 修改时间
        entity.setUpdTime(LocalDateTime.now());
        return super.updateById(entity);
    }


    @Override
    public boolean remakeKey(String bizSysId, String signType) {
        UpdateWrapper wrapper = new UpdateWrapper<BizSysSecretKeyConf>();
        wrapper.eq("biz_sys_id", bizSysId);
        wrapper.set("sign_type", signType);
        wrapper.set("biz_pri_key", CharacterUtils.getRandomString());
        wrapper.set("biz_pub_key", CharacterUtils.getRandomString());
        wrapper.set("upd_time", LocalDateTime.now());
        return update(wrapper);
    }


}
