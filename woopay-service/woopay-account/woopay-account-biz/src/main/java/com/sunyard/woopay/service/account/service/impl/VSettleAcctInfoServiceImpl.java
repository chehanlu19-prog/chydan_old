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
import com.sunyard.woopay.common.core.constant.enums.SettleAcctEnum;
import com.sunyard.woopay.service.account.entity.VSettleAcctInfo;
import com.sunyard.woopay.service.account.mapper.VSettleAcctInfoMapper;
import com.sunyard.woopay.service.account.service.VSettleAcctInfoService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 绑定账户信息表
 *
 * @author daoq.c
 * @date 2021-03-21 15:21:46
 */
@Service
public class VSettleAcctInfoServiceImpl extends ServiceImpl<VSettleAcctInfoMapper, VSettleAcctInfo> implements VSettleAcctInfoService {

    @Override
    public void create(VSettleAcctInfo vSettleAcctInfo) {
        // 账户类型：P-绑卡支付，W-提现绑卡
        vSettleAcctInfo.setAcctType(SettleAcctEnum.ACCT_TYPE_WITHDRAWAL.getCode());
        // 状态：1-正常，2-已解绑
        vSettleAcctInfo.setStatus(SettleAcctEnum.NORMAL.getCode());
        // 创建、修改时间
        LocalDateTime currentTime = LocalDateTime.now();
        vSettleAcctInfo.setCreatedTime(currentTime);
        vSettleAcctInfo.setUpdatedTime(currentTime);
        super.save(vSettleAcctInfo);
    }
}
