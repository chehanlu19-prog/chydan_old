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
import com.sunyard.woopay.service.account.entity.VAcctConsumeLog;
import com.sunyard.woopay.service.account.mapper.VAcctConsumeLogMapper;
import com.sunyard.woopay.service.account.service.VAcctConsumeLogService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 虚拟账务消费流水表
 *
 * @author daoq.c
 * @date 2021-03-29 20:41:05
 */
@Service
public class VAcctConsumeLogServiceImpl extends ServiceImpl<VAcctConsumeLogMapper, VAcctConsumeLog> implements VAcctConsumeLogService {

    @Override
    public List<VAcctConsumeLog> findAll(String arrivalFlag, String conFirmFlag) {
        return baseMapper.findAll(arrivalFlag, conFirmFlag);
    }

    @Override
    public List<VAcctConsumeLog> findNotAllocationAll(String arrivalFlag, String conFirmFlag) {
        return baseMapper.findNotAllocationAll(arrivalFlag, conFirmFlag);
    }

    @Override
    public List<VAcctConsumeLog> findNotArrival(String arrivalDate) {
        return baseMapper.findNotArrival(arrivalDate);
    }

    @Override
    public void updateRefundResult(VAcctConsumeLog vAcctConsumeLog) {
        baseMapper.updateRefundResult(vAcctConsumeLog);
    }
}
