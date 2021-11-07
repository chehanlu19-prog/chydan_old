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

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.service.payment.account.mapper.VMerchantApplyDetailMapper;
import com.sunyard.woopay.service.payment.account.service.VMerchantApplyDetailService;
import com.sunyard.woopay.service.payment.entity.VMerchantApplyDetail;
import org.springframework.stereotype.Service;

/**
 * 二级商户进件申请明细表
 *
 * @author hwx
 * @date 2021-03-18 10:50:32
 */
@Service
public class VMerchantApplyDetailServiceImpl extends ServiceImpl<VMerchantApplyDetailMapper, VMerchantApplyDetail> implements VMerchantApplyDetailService {

    @Override
    public VMerchantApplyDetail getByApplyId(String applyId) {
        return baseMapper.getByApplyId(applyId,"woopayx_account");
    }
}
