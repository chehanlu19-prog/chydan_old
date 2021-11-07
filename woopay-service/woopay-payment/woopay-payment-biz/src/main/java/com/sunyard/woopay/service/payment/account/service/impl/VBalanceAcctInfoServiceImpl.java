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

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.service.payment.account.mapper.VBalanceAcctInfoMapper;
import com.sunyard.woopay.service.payment.account.service.VBalanceAcctInfoService;
import com.sunyard.woopay.service.payment.dto.VBalanceAcctDto;
import com.sunyard.woopay.service.payment.entity.VBalanceAcctInfo;
import org.springframework.stereotype.Service;

/**
 * 电子账簿信息表
 *
 * @author hwx
 * @date 2021-03-18 10:50:25
 */
@Service
public class VBalanceAcctInfoServiceImpl extends ServiceImpl<VBalanceAcctInfoMapper, VBalanceAcctInfo> implements VBalanceAcctInfoService {
    @Override
    @DS("#last")
    public Page<VBalanceAcctInfo> pageList(Page page, VBalanceAcctDto vBalanceAcctInfo) {
        return baseMapper.listAll(page,vBalanceAcctInfo,"woopayx_account");
    }

//    @Override
//    public <E extends IPage<VBalanceAcctInfo>> E pageList(E page, VBalanceAcctInfo vBalanceAcctInfo) {
//        QueryWrapper<VBalanceAcctInfo> queryWrapper = new QueryWrapper();
//        queryWrapper.eq(vBalanceAcctInfo.getBalanceAcctNo()!=null,"balance_acct_no",vBalanceAcctInfo.getBalanceAcctNo())
//                .eq(vBalanceAcctInfo.getBizUserId()!=null,"biz_user_id",vBalanceAcctInfo.getBizUserId())
//                .eq(vBalanceAcctInfo.getRefBalanceAcctNo()!=null,"ref_balance_acct_no",vBalanceAcctInfo.getRefBalanceAcctNo())
//                .eq(vBalanceAcctInfo.getRefSysUserId()!=null,"ref_sys_user_id",vBalanceAcctInfo.getRefSysUserId())
//                .eq(vBalanceAcctInfo.getStatus()!=null,"status",vBalanceAcctInfo.getStatus());
//        return page(page, queryWrapper);
//    }
}
