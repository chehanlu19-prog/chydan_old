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

package com.sunyard.woopay.service.recon.service;

import com.sunyard.woopay.service.recon.entity.BoaBillTask;
import com.sunyard.woopay.service.recon.entity.BoaEvent;
import com.sunyard.woopay.service.recon.entity.BoaEventParamChannel;

/**
 * 消息事件通知任务
 *
 * @author pigx code generator
 * @date 2021-04-08 20:14:47
 */
public interface BoaEventTaskService{

    /**
     * 执行对账任务（异步）
     * @param boaEvent
     * @param boaEventParamChannel
     * @param boaBillTask
     */
    void execute(BoaEvent boaEvent, BoaEventParamChannel boaEventParamChannel, BoaBillTask boaBillTask);

    /**
     * 完成当前节点任务
     * @param billTaskId
     * @param billTaskState
     * @param flag
     * @param processInstanceId
     */
    void complete(String billTaskId, String billTaskState, String flag, String processInstanceId);
}
