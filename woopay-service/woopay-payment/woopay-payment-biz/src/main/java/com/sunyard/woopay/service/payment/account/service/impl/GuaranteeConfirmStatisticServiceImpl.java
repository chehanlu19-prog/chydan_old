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
import com.sunyard.woopay.service.payment.account.entity.GuaranteeConfirmStatistic;
import com.sunyard.woopay.service.payment.account.mapper.GuaranteeConfirmStatisticMapper;
import com.sunyard.woopay.service.payment.account.service.GuaranteeConfirmStatisticService;
import com.sunyard.woopay.service.payment.dto.GuaranteeConfirmStatisticDto;
import org.springframework.stereotype.Service;

/**
 * 担保结算统计
 *
 * @author pigx code generator
 * @date 2021-07-13 17:07:47
 */
@Service
public class GuaranteeConfirmStatisticServiceImpl extends ServiceImpl<GuaranteeConfirmStatisticMapper, GuaranteeConfirmStatistic> implements GuaranteeConfirmStatisticService {


    @Override
    public Page<GuaranteeConfirmStatistic> pageList(Page page, GuaranteeConfirmStatisticDto guaranteeConfirmStatisticDto) {
        QueryWrapper queryWrapper=new QueryWrapper();
        queryWrapper.eq(guaranteeConfirmStatisticDto.getBizSysId()!=null,"biz_sys_id",guaranteeConfirmStatisticDto.getBizSysId())
                .eq(guaranteeConfirmStatisticDto.getBizUsrId()!=null,"biz_usr_id",guaranteeConfirmStatisticDto.getBizUsrId()).orderByDesc("id");
        if(ArrayUtil.isNotEmpty(guaranteeConfirmStatisticDto.getAcctDate())){
            queryWrapper.between("acct_date",guaranteeConfirmStatisticDto.getAcctDate()[0],guaranteeConfirmStatisticDto.getAcctDate()[1]);

        }
        return baseMapper.selectPage(page,queryWrapper);
    }
}
