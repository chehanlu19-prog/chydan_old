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
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.service.account.entity.GuaranteeConfirmStatistic;
import com.sunyard.woopay.service.account.mapper.GuaranteeConfirmStatisticMapper;
import com.sunyard.woopay.service.account.mapper.VGuaranteeConfirmLogMapper;
import com.sunyard.woopay.service.account.service.GuaranteeConfirmStatisticService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 担保结算统计
 *
 * @author pigx code generator
 * @date 2021-07-13 17:07:47
 */
@Service
public class GuaranteeConfirmStatisticServiceImpl extends ServiceImpl<GuaranteeConfirmStatisticMapper, GuaranteeConfirmStatistic> implements GuaranteeConfirmStatisticService {

    @Autowired
    private VGuaranteeConfirmLogMapper vGuaranteeConfirmLogMapper;

    @Override
    public List<GuaranteeConfirmStatistic> selectConfirmStatisticsByDate(String lastDay) {
        List<Map<String,Object>> objList = vGuaranteeConfirmLogMapper.selectConfirmStatisticsByDate(lastDay);
        List <GuaranteeConfirmStatistic> confirmStatisticsList = new ArrayList<>();
        for(Object object : objList){
            GuaranteeConfirmStatistic guaranteeConfirmStatistic = ConvertUtils.convertData(object, GuaranteeConfirmStatistic.class);
            confirmStatisticsList.add(guaranteeConfirmStatistic);
        }
        return confirmStatisticsList;
    }
}
