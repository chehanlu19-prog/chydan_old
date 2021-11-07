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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.service.payment.account.mapper.VSettleAcctInfoMapper;
import com.sunyard.woopay.service.payment.account.service.VSettleAcctInfoService;
import com.sunyard.woopay.service.payment.entity.VSettleAcctInfo;
import org.springframework.stereotype.Service;

/**
 * 绑定账户信息表
 *
 * @author hwx
 * @date 2021-03-18 10:50:13
 */
@Service
public class VSettleAcctInfoServiceImpl extends ServiceImpl<VSettleAcctInfoMapper, VSettleAcctInfo> implements VSettleAcctInfoService {

    @Override
    public Page<VSettleAcctInfo> pageList(Page page, VSettleAcctInfo vSettleAcctInfo) {
        return baseMapper.pageList(page,vSettleAcctInfo,"woopayx_account");
    }
}
