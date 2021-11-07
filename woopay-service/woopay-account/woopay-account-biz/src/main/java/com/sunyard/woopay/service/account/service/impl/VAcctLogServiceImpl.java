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
import com.sunyard.woopay.common.core.constant.enums.AcctStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.IsNotifyFlagEnum;
import com.sunyard.woopay.common.core.constant.enums.QueryFlagEnum;
import com.sunyard.woopay.service.account.entity.VAcctLog;
import com.sunyard.woopay.service.account.mapper.VAcctLogMapper;
import com.sunyard.woopay.service.account.service.VAcctLogService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 虚拟账务流水主表
 *
 * @author daoq.c
 * @date 2021-03-29 20:41:04
 */
@Service
public class VAcctLogServiceImpl extends ServiceImpl<VAcctLogMapper, VAcctLog> implements VAcctLogService {

    @Override
    public void saveVacctLog(VAcctLog vAcctLog) {
        LocalDateTime currentTime = LocalDateTime.now();
        vAcctLog.setCreatedTime(currentTime);
        vAcctLog.setUpdatedTime(currentTime);
        vAcctLog.setQueryFlag(QueryFlagEnum.NO.getCode());
        vAcctLog.setNotifyFlag(IsNotifyFlagEnum.NO.getCode());
        vAcctLog.setStatus(AcctStatusEnum.INIT.getCode());
        super.save(vAcctLog);
    }

    @Override
    public void updateVacctLog(VAcctLog vAcctLog) {
        LocalDateTime currentTime = LocalDateTime.now();
        vAcctLog.setUpdatedTime(currentTime);
        super.updateById(vAcctLog);
    }
}
