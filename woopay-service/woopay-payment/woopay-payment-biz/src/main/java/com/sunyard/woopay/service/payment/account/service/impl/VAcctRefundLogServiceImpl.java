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
import com.sunyard.woopay.service.payment.account.entity.VAcctRefundLog;
import com.sunyard.woopay.service.payment.account.mapper.VAcctRefundLogMapper;
import com.sunyard.woopay.service.payment.account.service.VAcctRefundLogService;
import com.sunyard.woopay.service.payment.dto.VAcctRefundLogDto;
import org.springframework.stereotype.Service;

/**
 * 虚拟账退款流水表
 *
 * @author daoq.c
 * @date 2021-04-11 11:28:18
 */
@Service
public class VAcctRefundLogServiceImpl extends ServiceImpl<VAcctRefundLogMapper, VAcctRefundLog> implements VAcctRefundLogService {


    @Override
    public Page<VAcctRefundLog> pageList(Page page, VAcctRefundLogDto vAcctRefundLogDto) {
        QueryWrapper queryWrapper=new QueryWrapper();
        queryWrapper.eq(vAcctRefundLogDto.getBizSysId()!=null,"biz_sys_id",vAcctRefundLogDto.getBizSysId())
                .eq(vAcctRefundLogDto.getBizUsrId()!=null,"biz_usr_id",vAcctRefundLogDto.getBizUsrId())
                .eq(vAcctRefundLogDto.getAcctType()!=null,"acct_type",vAcctRefundLogDto.getAcctType())
                .eq(vAcctRefundLogDto.getStatus()!=null,"status",vAcctRefundLogDto.getStatus()).orderByDesc("refund_id");
        if(ArrayUtil.isNotEmpty(vAcctRefundLogDto.getAcctDate())){
            queryWrapper.between("acct_date",vAcctRefundLogDto.getAcctDate()[0],vAcctRefundLogDto.getAcctDate()[1]);
        }
        return baseMapper.selectPage(page,queryWrapper);
    }
}
