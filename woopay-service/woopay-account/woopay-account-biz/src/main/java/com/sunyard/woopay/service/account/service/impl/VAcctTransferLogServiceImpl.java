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
import com.sunyard.woopay.service.account.entity.VAcctTransferLog;
import com.sunyard.woopay.service.account.mapper.VAcctTransferLogMapper;
import com.sunyard.woopay.service.account.service.VAcctTransferLogService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 虚拟账转账流水表
 *
 * @author daoq.c
 * @date 2021-03-29 20:41:05
 */
@Service
public class VAcctTransferLogServiceImpl extends ServiceImpl<VAcctTransferLogMapper, VAcctTransferLog> implements VAcctTransferLogService {

    @Override
    public void record(VAcctTransferLog vAcctTransferLog) {
        vAcctTransferLog.setStatus(AcctStatusEnum.INIT.getCode());
        LocalDateTime currentTime = LocalDateTime.now();
        vAcctTransferLog.setCreatedTime(currentTime);
        vAcctTransferLog.setUpdatedTime(currentTime);
        super.save(vAcctTransferLog);
    }

    @Override
    public void update(VAcctTransferLog vAcctTransferLog) {
        vAcctTransferLog.setStatus(AcctStatusEnum.INIT.getCode());
        LocalDateTime currentTime = LocalDateTime.now();
        vAcctTransferLog.setUpdatedTime(currentTime);
        super.updateById(vAcctTransferLog);
    }
}
