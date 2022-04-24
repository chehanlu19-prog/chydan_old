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

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.data.entity.ReStatisticsCollectMch;
import com.sunyard.woopay.data.mapper.ReStatisticsCollectMchMapper;
import com.sunyard.woopay.data.po.CollectionPo;
import com.sunyard.woopay.service.recon.service.ReStatisticsCollectMchService;
import org.springframework.stereotype.Service;

/**
 * 商户账务汇总统计数据表
 *
 * @author pigx code generator
 * @date 2022-04-08 16:57:12
 */
@Service
public class ReStatisticsCollectMchServiceImpl extends ServiceImpl<ReStatisticsCollectMchMapper, ReStatisticsCollectMch> implements ReStatisticsCollectMchService {

    @Override
    public CollectionPo collectSettle(String organId, String billDate) {
        return baseMapper.calcInAmt(organId, billDate);
    }
}
