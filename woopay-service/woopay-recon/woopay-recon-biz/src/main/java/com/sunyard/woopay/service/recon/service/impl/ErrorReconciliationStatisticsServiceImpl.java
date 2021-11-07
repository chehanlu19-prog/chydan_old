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
package com.sunyard.woopay.service.recon.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.service.recon.dto.ErrorReconciliationStatisticsDto;
import com.sunyard.woopay.service.recon.entity.ErrorReconciliationStatistics;
import com.sunyard.woopay.service.recon.mapper.ErrorReconciliationStatisticsMapper;
import com.sunyard.woopay.service.recon.service.ErrorReconciliationStatisticsService;
import org.springframework.stereotype.Service;

/**
 * 差错对账统计
 *
 * @author wd
 * @date 2021-05-26 10:39:46
 */
@Service
public class ErrorReconciliationStatisticsServiceImpl extends ServiceImpl<ErrorReconciliationStatisticsMapper, ErrorReconciliationStatistics> implements ErrorReconciliationStatisticsService {

    @Override
    public Page<ErrorReconciliationStatistics> pageList(Page page, ErrorReconciliationStatisticsDto errorReconciliationStatisticsDto) {
//        QueryWrapper queryWrapper=new QueryWrapper();
//        queryWrapper.eq(errorReconciliationStatisticsDto.getEventId()!=null,"event_id",errorReconciliationStatisticsDto.getEventId()).orderByDesc("id");
//        if(ArrayUtil.isNotEmpty(errorReconciliationStatisticsDto.getStatisticsTime())){
//            queryWrapper.between("statistics_time",errorReconciliationStatisticsDto.getStatisticsTime()[0],errorReconciliationStatisticsDto.getStatisticsTime()[1]);
//        }
        return baseMapper.pageList(page,errorReconciliationStatisticsDto);
    }

    @Override
    public Page<ErrorReconciliationStatistics> selectErrorForm(Page page, ErrorReconciliationStatisticsDto errorReconciliationStatisticsDto) {
        return baseMapper.selectErrorForm(page,errorReconciliationStatisticsDto);
    }
}
