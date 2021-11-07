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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.sunyard.woopay.common.data.resolver.ParamResolver;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.payment.entity.BizBlacklist;
import com.sunyard.woopay.service.payment.mapper.BizBlacklistMapper;
import com.sunyard.woopay.service.payment.service.BizBlacklistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 黑名单
 *
 * @author pigx code generator
 * @date 2021-07-20 09:42:22
 */
@Service
public class BizBlacklistServiceImpl extends ServiceImpl<BizBlacklistMapper, BizBlacklist> implements BizBlacklistService {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;


    @Override
    public Page<BizBlacklist> pageList(Page page, BizBlacklist bizBlacklist) {
        QueryWrapper queryWrapper=new QueryWrapper();
        queryWrapper.eq(bizBlacklist.getBizSysId()!=null,"biz_sys_id",bizBlacklist.getBizSysId())
                .like(bizBlacklist.getBizUserId()!=null,"biz_user_id",bizBlacklist.getBizUserId()).orderByDesc("id");
        return baseMapper.selectPage(page,queryWrapper);
    }

    @Override
    public Boolean saveInfo(BizBlacklist bizBlacklist) {
        bizBlacklist.setId(sequence.nextNo());
        bizBlacklist.setStatus(ParamResolver.getStr("BIZ_SYS_STATUS"));
        bizBlacklist.setCreatedTime(LocalDateTime.now());
        bizBlacklist.setUpdatedTime(LocalDateTime.now());
        bizBlacklist.setCreatedUserId(SecurityUtils.getUser().getId().toString());
        return SqlHelper.retBool(baseMapper.insert(bizBlacklist));
    }

    @Override
    public Boolean updateByInfo(BizBlacklist bizBlacklist) {
        bizBlacklist.setUpdatedTime(LocalDateTime.now());
        return SqlHelper.retBool(baseMapper.updateById(bizBlacklist));
    }

    @Override
    public Boolean checkBlack(String bizSysId,String bizUserId) {
        QueryWrapper queryWrapper=new QueryWrapper();
        queryWrapper.eq("biz_sys_id",bizSysId);
        queryWrapper.eq("biz_user_id",bizUserId);
        return SqlHelper.retBool(baseMapper.selectCount(queryWrapper));
    }
}
