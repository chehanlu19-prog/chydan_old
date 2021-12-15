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
package com.sunyard.woopay.service.account.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.AcctLogApply;
import com.sunyard.woopay.data.mapper.AcctLogApplyMapper;
import com.sunyard.woopay.service.account.service.AcctLogApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 开户申请表
 *
 * @author daoq.c
 * @date 2021-11-23 21:23:16
 */
@Service
public class AcctLogApplyServiceImpl extends ServiceImpl<AcctLogApplyMapper, AcctLogApply> implements AcctLogApplyService {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Override
    public Boolean insert(AcctLogApply acctLogApply) {
        // 生成主键
        String id = sequence.nextNo();
        acctLogApply.setApplyId(id);
        acctLogApply.setApplyStatus("I");
        acctLogApply.setDeletedFlag("0");
        LocalDateTime currentTime = LocalDateTime.now();
        acctLogApply.setUpdatedTime(currentTime);
        acctLogApply.setCreatedTime(currentTime);
        return super.save(acctLogApply);
    }

    @Override
    public Boolean update(AcctLogApply acctLogApply) {
        LocalDateTime currentTime = LocalDateTime.now();
        acctLogApply.setUpdatedTime(currentTime);
        return super.updateById(acctLogApply);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean againInsert(AcctLogApply oldAcctLogApply, AcctLogApply newAcctLogApply) {
        // 伪删除上次申请记录
        LocalDateTime currentTime = LocalDateTime.now();
        oldAcctLogApply.setUpdatedTime(currentTime);
        oldAcctLogApply.setDeletedFlag("1");
        super.updateById(oldAcctLogApply);
        // 再次新增申请记录
        String id = sequence.nextNo();
        newAcctLogApply.setApplyId(id);
        newAcctLogApply.setApplyStatus("I");
        newAcctLogApply.setDeletedFlag("0");
        newAcctLogApply.setCreatedTime(currentTime);
        newAcctLogApply.setUpdatedTime(currentTime);
        return super.save(newAcctLogApply);
    }

    @Override
    public List<AcctLogApply> queryByNotFinishApplyStatus() {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("apply_status","I");
        queryWrapper.eq("apply_status","P");
        queryWrapper.eq("apply_status","B");
        queryWrapper.eq("deleted_flag","0");
        return super.list(queryWrapper);
    }
}
