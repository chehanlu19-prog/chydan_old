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
package com.sunyard.woopay.service.payment.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.service.payment.entity.BizMajorEventLog;
import com.sunyard.woopay.service.payment.mapper.BizMajorEventLogMapper;
import com.sunyard.woopay.service.payment.service.BizMajorEventLogService;
import org.springframework.stereotype.Service;

/**
 * 重要事件日志表
 *
 * @author pigx code generator
 * @date 2020-12-29 09:23:24
 */
@Service
public class BizMajorEventLogServiceImpl extends ServiceImpl<BizMajorEventLogMapper, BizMajorEventLog> implements BizMajorEventLogService {

    @Override
    public Page getLogByPage(Page page, BizMajorEventLog bizMajorEventLog) {
       return  null;
    }
}
