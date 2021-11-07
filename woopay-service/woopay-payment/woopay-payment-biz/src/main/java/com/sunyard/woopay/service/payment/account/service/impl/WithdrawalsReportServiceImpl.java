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
import com.sunyard.woopay.service.payment.account.entity.WithdrawalsReport;
import com.sunyard.woopay.service.payment.account.mapper.WithdrawalsReportMapper;
import com.sunyard.woopay.service.payment.account.service.WithdrawalsReportService;
import com.sunyard.woopay.service.payment.dto.WithdrawalsReportDto;
import org.springframework.stereotype.Service;

/**
 * 提现交易统计
 *
 * @author pigx code generator
 * @date 2021-06-01 15:01:23
 */
@Service
public class WithdrawalsReportServiceImpl extends ServiceImpl<WithdrawalsReportMapper, WithdrawalsReport> implements WithdrawalsReportService {

    @Override
    public Page<WithdrawalsReport> pageList(Page page, WithdrawalsReportDto withdrawalsReportDto) {
        QueryWrapper queryWrapper=new QueryWrapper();
        queryWrapper.eq(withdrawalsReportDto.getBizSysId()!=null,"biz_sys_id",withdrawalsReportDto.getBizSysId())
                .eq(withdrawalsReportDto.getMerchantId()!=null,"merchant_id",withdrawalsReportDto.getMerchantId()).orderByDesc("id");
        if(ArrayUtil.isNotEmpty(withdrawalsReportDto.getWithdrawalDate())){
            queryWrapper.between("withdrawal_date",withdrawalsReportDto.getWithdrawalDate()[0],withdrawalsReportDto.getWithdrawalDate()[1]);

        }
        return baseMapper.selectPage(page,queryWrapper);
//        return baseMapper.pageList(page,withdrawalsReportDto,"woopayx_account");
    }
}
