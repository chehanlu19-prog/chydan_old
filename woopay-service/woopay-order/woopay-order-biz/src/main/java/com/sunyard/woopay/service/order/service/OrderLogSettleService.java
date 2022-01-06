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

package com.sunyard.woopay.service.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.data.entity.OrderLogSettle;
import com.sunyard.woopay.data.po.CollectionPo;

/**
 * 结算日志表
 *
 * @author xin.zh
 * @date 2021-12-22 19:21:49
 */
public interface OrderLogSettleService extends IService<OrderLogSettle> {

    OrderLogSettle findOne(String organId, String billDate);

    CollectionPo calcInAmt(String organId, String billDate);
}
