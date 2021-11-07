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
package com.sunyard.woopay.service.payment.service.impl;

import cn.hutool.core.util.ArrayUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.service.payment.dto.RiskManageErrorLogDto;
import com.sunyard.woopay.service.payment.entity.RiskManageErrorLog;
import com.sunyard.woopay.service.payment.mapper.RiskManageErrorLogMapper;
import com.sunyard.woopay.service.payment.service.RiskManageErrorLogService;
import org.springframework.stereotype.Service;

/**
 * 风控异常交易记录表
 *
 * @author pigx code generator
 * @date 2021-07-26 10:07:36
 */
@Service
public class RiskManageErrorLogServiceImpl extends ServiceImpl<RiskManageErrorLogMapper, RiskManageErrorLog> implements RiskManageErrorLogService {

    @Override
    public Page<RiskManageErrorLog> pageList(Page page, RiskManageErrorLogDto riskManageErrorLogDto) {
        QueryWrapper queryWrapper=new QueryWrapper();
        queryWrapper.eq(riskManageErrorLogDto.getRiskManageType()!=null,"risk_manage_type",riskManageErrorLogDto.getRiskManageType())
                .eq(riskManageErrorLogDto.getTransType()!=null,"trans_type",riskManageErrorLogDto.getTransType())
                .eq(riskManageErrorLogDto.getBizSysId()!=null,"biz_sys_id",riskManageErrorLogDto.getBizSysId())
                .eq(riskManageErrorLogDto.getBizUsrId()!=null,"biz_usr_id",riskManageErrorLogDto.getBizUsrId()).orderByAsc("id");
        if(ArrayUtil.isNotEmpty(riskManageErrorLogDto.getTransTime())){
            queryWrapper.between("trans_time",riskManageErrorLogDto.getTransTime()[0],riskManageErrorLogDto.getTransTime()[1]);

        }
        return baseMapper.selectPage(page,queryWrapper);
    }
}
