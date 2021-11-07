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
import com.sunyard.woopay.service.message.dto.MessageNotify;
import com.sunyard.woopay.service.message.entity.MessageEvent;
import com.sunyard.woopay.service.message.entity.MessageEventNotifyTask;
import com.sunyard.woopay.service.message.mapper.MessageEventNotifyTaskMapper;
import com.sunyard.woopay.service.message.service.MessageEventNotifyTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 消息事件通知任务
 *
 * @author pigx code generator
 * @date 2021-04-08 20:14:47
 */
@Service
public class MessageEventNotifyTaskServiceImpl extends ServiceImpl<MessageEventNotifyTaskMapper, MessageEventNotifyTask> implements MessageEventNotifyTaskService {

    @Autowired
    private SendMessageToQueueServiceImpl sendMessageToQueueService;

    @Override
    public boolean save(MessageEventNotifyTask entity) {
        LocalDateTime currentTime = LocalDateTime.now();
        entity.setCreateTime(currentTime);
        entity.setUpdateTime(currentTime);
        return super.save(entity);
    }

    /**
     * 异步执行消息通知任务
     *
     * @param entity
     * @param messageEvent
     * @return
     */
    @Async
    @Override
    public void execute(MessageEventNotifyTask entity, MessageEvent messageEvent) {
        MessageNotify messageNotify = new MessageNotify(entity, messageEvent);
        sendMessageToQueueService.send(messageNotify, null);
        // 更新任务状态
        entity.setResult("B");
        entity.setResultDescription("已进入消息队列");
        this.updateById(entity);
    }

    @Override
    public boolean updateById(MessageEventNotifyTask entity) {
        entity.setUpdateTime(LocalDateTime.now());
        return super.updateById(entity);
    }
}
