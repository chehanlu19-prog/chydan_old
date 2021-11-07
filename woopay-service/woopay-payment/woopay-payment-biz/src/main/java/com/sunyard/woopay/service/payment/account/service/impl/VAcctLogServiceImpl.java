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

import cn.hutool.core.util.ArrayUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.service.payment.account.entity.VAcctLog;
import com.sunyard.woopay.service.payment.account.mapper.VAcctLogMapper;
import com.sunyard.woopay.service.payment.account.service.VAcctLogService;
import com.sunyard.woopay.service.payment.dto.VAcctLogDto;
import org.springframework.stereotype.Service;

/**
 * 虚拟账务流水主表
 *
 * @author daoq.c
 * @date 2021-03-29 20:41:04
 */
@Service
public class VAcctLogServiceImpl extends ServiceImpl<VAcctLogMapper, VAcctLog> implements VAcctLogService {

    @Override
    public Page<VAcctLog> pageList(Page page, VAcctLogDto vAcctLogDto) {
        QueryWrapper queryWrapper=new QueryWrapper();
        queryWrapper.eq(vAcctLogDto.getBizSysId()!=null,"biz_sys_id",vAcctLogDto.getBizSysId())
                .eq(vAcctLogDto.getBizUsrId()!=null,"biz_usr_id",vAcctLogDto.getBizUsrId())
                .eq(vAcctLogDto.getAcctType()!=null,"acct_type",vAcctLogDto.getAcctType())
                .eq(vAcctLogDto.getAcctRouteId()!=null,"acct_route_id",vAcctLogDto.getAcctRouteId())
                .eq(vAcctLogDto.getGateChnId()!=null,"gate_chn_id",vAcctLogDto.getGateChnId())
                .eq(vAcctLogDto.getGateBankId()!=null,"gate_bank_id",vAcctLogDto.getGateBankId()).orderByDesc("acct_id");
        if(ArrayUtil.isNotEmpty(vAcctLogDto.getAcctDate())){
            queryWrapper.between("acct_date",vAcctLogDto.getAcctDate()[0],vAcctLogDto.getAcctDate()[1]);
        }
        return baseMapper.selectPage(page,queryWrapper);
    }
}
