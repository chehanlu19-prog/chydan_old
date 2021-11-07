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
import com.sunyard.woopay.service.account.entity.VAcctRefundLog;
import com.sunyard.woopay.service.account.mapper.VAcctRefundLogMapper;
import com.sunyard.woopay.service.account.service.VAcctRefundLogService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 虚拟账退款流水表
 *
 * @author daoq.c
 * @date 2021-04-11 11:28:18
 */
@Service
public class VAcctRefundLogServiceImpl extends ServiceImpl<VAcctRefundLogMapper, VAcctRefundLog> implements VAcctRefundLogService {

    @Override
    public void updateVAcctRefundLog(VAcctRefundLog vAcctRefundLog) {
        LocalDateTime currentTime = LocalDateTime.now();
        vAcctRefundLog.setUpdatedTime(currentTime);
        super.updateById(vAcctRefundLog);
    }
}
