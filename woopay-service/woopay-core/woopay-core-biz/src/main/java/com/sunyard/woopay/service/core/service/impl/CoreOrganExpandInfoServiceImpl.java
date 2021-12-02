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
package com.sunyard.woopay.service.core.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CoreOrganExpandInfo;
import com.sunyard.woopay.data.mapper.CoreOrganExpandInfoMapper;
import com.sunyard.woopay.service.core.service.CoreOrganExpandInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 机构扩展信息表
 *
 * @author pigx code generator
 * @date 2021-11-19 15:26:43
 */
@Service
public class CoreOrganExpandInfoServiceImpl extends ServiceImpl<CoreOrganExpandInfoMapper, CoreOrganExpandInfo> implements CoreOrganExpandInfoService {
    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Override
    public Boolean saveInfo(CoreOrganExpandInfo coreOrganExpandInfo) {
        coreOrganExpandInfo.setOrganExpandId(sequence.nextNo());
        coreOrganExpandInfo.setCreatedTime(LocalDateTime.now());
        coreOrganExpandInfo.setUpdatedTime(LocalDateTime.now());
        coreOrganExpandInfo.setDeletedFlag("Y");
        return SqlHelper.retBool(baseMapper.insert(coreOrganExpandInfo));
    }
}
