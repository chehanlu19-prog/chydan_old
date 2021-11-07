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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.constant.enums.QueryFlagEnum;
import com.sunyard.woopay.common.core.constant.enums.UserApplyEnum;
import com.sunyard.woopay.service.account.entity.VAccountApplyLog;
import com.sunyard.woopay.service.account.entity.VUserApplication;
import com.sunyard.woopay.service.account.entity.VUsrInfo;
import com.sunyard.woopay.service.account.mapper.VAccountApplyLogMapper;
import com.sunyard.woopay.service.account.mapper.VUserApplicationMapper;
import com.sunyard.woopay.service.account.mapper.VUsrInfoMapper;
import com.sunyard.woopay.service.account.service.VAccountApplyLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 账户进件申请流水表
 *
 * @author daoq.c
 * @date 2021-03-21 11:10:55
 */
@Service
public class VAccountApplyLogServiceImpl extends ServiceImpl<VAccountApplyLogMapper, VAccountApplyLog> implements VAccountApplyLogService {

    @Autowired
    private VUserApplicationMapper vUserApplicationMapper;
    @Autowired
    private VUsrInfoMapper vUsrInfoMapper;

    @Override
    public void record(VAccountApplyLog vAccountApplyLog) {
        vAccountApplyLog.setStatus(UserApplyEnum.APPLY_INIT.getCode());
        vAccountApplyLog.setIsQuery(QueryFlagEnum.NO.getCode());
        // 创建、修改时间
        LocalDateTime currentTime = LocalDateTime.now();
        vAccountApplyLog.setCreatedTime(currentTime);
        vAccountApplyLog.setUpdatedTime(currentTime);
        super.save(vAccountApplyLog);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(VAccountApplyLog vAccountApplyLog) {
        // 更新进件流水表
        LocalDateTime currentTime = LocalDateTime.now();
        vAccountApplyLog.setUpdatedTime(currentTime);
        super.updateById(vAccountApplyLog);

        // 更新进件申请表
        VUserApplication vUserApplication = new VUserApplication();
        vUserApplication.setApplyId(vAccountApplyLog.getReqApplyId());
        vUserApplication.setResApplyId(vAccountApplyLog.getApplyId());
        vUserApplication.setApplyResult(vAccountApplyLog.getStatus());
        vUserApplication.setAcctValidation(vAccountApplyLog.getAcctValidation());
        vUserApplication.setUpdatedTime(currentTime);
        vUserApplicationMapper.updateById(vUserApplication);

        // 更新用户进件状态
        VUsrInfo vUsrInfo = new VUsrInfo();
        vUsrInfo.setApplyFlag(vAccountApplyLog.getStatus());
        vUsrInfo.setUpdatedTime(currentTime);
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("biz_usr_id", vAccountApplyLog.getBizUsrId());
        queryWrapper.eq("usr_type", vAccountApplyLog.getUserType());
    }

}
