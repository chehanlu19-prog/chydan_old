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
package com.sunyard.woopay.service.payment.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.constant.CacheConstants;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.data.resolver.ParamResolver;
import com.sunyard.woopay.common.security.util.RsaUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.payment.entity.BizSysSecretKeyConf;
import com.sunyard.woopay.service.payment.mapper.BizSysSecretKeyConfMapper;
import com.sunyard.woopay.service.payment.service.BizSysSecretKeyConfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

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

    @Value("${security.api.private-key}")
    private String privateKey;

    @Value("${security.api.public-key}")
    private String publicKey;

    @Autowired
    private RedisTemplate redisTemplate;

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
        wrapper.eq("sign_type", signType);
        try {
            Map<String, Object> keyPair = RsaUtils.generateKeyPair();
            wrapper.set("biz_pri_key", RsaUtils.getPrivateKey(keyPair));
            wrapper.set("biz_pub_key", RsaUtils.getPublicKey(keyPair));
            wrapper.set("our_pub_key", this.publicKey);
            wrapper.set("our_pri_key", this.privateKey);
        } catch (Exception e) {
            throw new RuntimeException("生成RSA2秘钥对出现异常:", e);
        }
        wrapper.set("upd_time", LocalDateTime.now());
        String redisKey = String.format("%s:%s", CacheConstants.BIZ_SYS_PUBLIC_KEY, bizSysId);
        redisTemplate.delete(redisKey);
        return update(wrapper);
    }

    @Override
    public boolean initSecret(String bizSysId, String signType) {
        BizSysSecretKeyConf entity = new BizSysSecretKeyConf();
        entity.setBizSysId(bizSysId);
        entity.setSignType(signType);
        String id = sequence.nextNo();
        entity.setId(id);
        entity.setStatus(ParamResolver.getStr("SECRET_STATUS"));
        // 创建时间
        entity.setCrtTime(LocalDateTime.now());
        entity.setUpdTime(LocalDateTime.now());
        //模拟生成公私钥或者密钥
        entity.setOurPriKey(this.privateKey);
        entity.setOurPubKey(this.publicKey);
        if (!StringUtils.equals(signType, "B")) {
            throw new RuntimeException("暂时不支持RSA2以外的签名方式");
        }
        try {
            Map<String, Object> keyPair = RsaUtils.generateKeyPair();
            entity.setBizPubKey(RsaUtils.getPublicKey(keyPair));
            entity.setBizPriKey(RsaUtils.getPrivateKey(keyPair));
        } catch (Exception e) {
            throw new RuntimeException("生成RSA2秘钥对出现异常:", e);
        }
        return super.save(entity);
    }
}
