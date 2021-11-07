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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.service.recon.dto.BoaBillTaskDto;
import com.sunyard.woopay.service.recon.entity.BoaBillTask;

import java.util.List;

/**
 * 
 *
 * @author daoq.c
 * @date 2021-05-13 14:48:06
 */
public interface BoaBillTaskService extends IService<BoaBillTask> {

    BoaBillTask saveTask(String eventId, String bizSysId, String boaDate);

    Page<BoaBillTask> pageList(Page page,BoaBillTask boaBillTask);

    void updateTask(String id, String state);

    /**
     * 通过任务ID查询任务信息关联信息（非历史数据）
     * @param id
     * @return
     */
    BoaBillTaskDto getTaskById(String id);

    List<BoaBillTask> findBoaBillTasks(String bizSysId, String boaDate, String eventType);
}
