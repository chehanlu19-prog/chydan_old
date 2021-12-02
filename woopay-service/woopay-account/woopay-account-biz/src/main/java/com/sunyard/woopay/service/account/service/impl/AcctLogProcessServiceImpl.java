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

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.AcctLogProcess;
import com.sunyard.woopay.data.mapper.AcctLogProcessMapper;
import com.sunyard.woopay.service.account.service.AcctLogProcessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 账户开通流程表
 *
 * @author daoq.c
 * @date 2021-11-24 20:40:42
 */
@Service
public class AcctLogProcessServiceImpl extends ServiceImpl<AcctLogProcessMapper, AcctLogProcess> implements AcctLogProcessService {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Override
    public Boolean insert(AcctLogProcess acctLogProcess) {
        // 生成主键
        String id = sequence.nextNo();
        acctLogProcess.setProcessId(id);

        // TODO 状态标识定义枚举
        acctLogProcess.setImageFileFlag("01");
        acctLogProcess.setBindCardFlag("01");
        acctLogProcess.setOpenFlag("01");
        acctLogProcess.setSignFlag("01");
        acctLogProcess.setApplyFlag("01");
        acctLogProcess.setStatus("I");
        LocalDateTime currentTime = LocalDateTime.now();
        acctLogProcess.setUpdatedTime(currentTime);
        acctLogProcess.setCreatedTime(currentTime);
        return super.save(acctLogProcess);
    }

    @Override
    public Boolean update(AcctLogProcess acctLogProcess) {
        LocalDateTime currentTime = LocalDateTime.now();
        acctLogProcess.setUpdatedTime(currentTime);
        return super.updateById(acctLogProcess);
    }
}
