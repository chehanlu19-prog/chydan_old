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
package com.sunyard.woopay.service.payment.account.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.sunyard.woopay.service.payment.account.entity.VWithdrawalsLog;
import com.sunyard.woopay.service.payment.account.mapper.VWithdrawalsLogMapper;
import com.sunyard.woopay.service.payment.account.service.VWithdrawalsLogService;
import com.sunyard.woopay.service.payment.dto.VWithdrawalsLogDto;
import com.sunyard.woopay.service.payment.dto.VWithdrawalsLogEntity;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 提现流水表
 *
 * @author pigx code generator
 * @date 2021-04-01 16:55:31
 */
@Service
public class VWithdrawalsLogServiceImpl extends ServiceImpl<VWithdrawalsLogMapper, VWithdrawalsLog> implements VWithdrawalsLogService {

    @Override
    public Page<VWithdrawalsLog> pageList(Page page, VWithdrawalsLogDto vWithdrawalsLogDto) {
        return baseMapper.pageList(page,vWithdrawalsLogDto,"woopayx_account");
    }

    @Override
    public Boolean deleteBywithdrawalId(String id) {
        return SqlHelper.retBool(baseMapper.deleteBywithdrawalId(id,"woopayx_account"));
    }

    @Override
    public List<VWithdrawalsLogEntity> excelList(VWithdrawalsLogDto vWithdrawalsLogDto) {
        return baseMapper.excelList(vWithdrawalsLogDto,"woopayx_account");
    }
}
