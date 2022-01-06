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
package com.sunyard.woopay.service.order.service.Impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.data.entity.OrderLogSettle;
import com.sunyard.woopay.data.mapper.OrderLogPayMapper;
import com.sunyard.woopay.data.mapper.OrderLogSettleMapper;
import com.sunyard.woopay.data.po.CollectionPo;
import com.sunyard.woopay.service.order.service.OrderLogSettleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 结算日志表
 *
 * @author xin.zh
 * @date 2021-12-22 19:21:49
 */
@Service
public class OrderLogSettleServiceImpl extends ServiceImpl<OrderLogSettleMapper, OrderLogSettle> implements OrderLogSettleService {

    @Autowired
    private OrderLogPayMapper orderLogPayMapper;

    @Override
    public OrderLogSettle findOne(String organId, String billDate) {
        return this.getOne(Wrappers.<OrderLogSettle>lambdaQuery().eq(OrderLogSettle::getOrganId, organId).eq(OrderLogSettle::getBillDate, billDate));
    }

    @Override
    public CollectionPo calcInAmt(String organId, String billDate) {
        return orderLogPayMapper.calcInAmt(organId, billDate);
    }
}
