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
package com.sunyard.woopay.service.message.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.service.message.entity.MessageEventNotifyLog;
import com.sunyard.woopay.service.message.mapper.MessageEventNotifyLogMapper;
import com.sunyard.woopay.service.message.service.MessageEventNotifyLogService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 消息事件通知记录
 *
 * @author pigx code generator
 * @date 2021-04-08 20:14:48
 */
@Service
public class MessageEventNotifyLogServiceImpl extends ServiceImpl<MessageEventNotifyLogMapper, MessageEventNotifyLog> implements MessageEventNotifyLogService {
    @Override
    public boolean save(MessageEventNotifyLog entity) {
        LocalDateTime time = LocalDateTime.now();
        entity.setCreateTime(time);
        entity.setUpdateTime(time);
        return super.save(entity);
    }
}
