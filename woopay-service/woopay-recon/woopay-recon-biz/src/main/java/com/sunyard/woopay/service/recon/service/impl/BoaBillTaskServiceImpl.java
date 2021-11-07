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
package com.sunyard.woopay.service.recon.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.constant.enums.BoaTaskEnum;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.recon.dto.BoaBillTaskDto;
import com.sunyard.woopay.service.recon.entity.BoaBillTask;
import com.sunyard.woopay.service.recon.mapper.BoaBillTaskMapper;
import com.sunyard.woopay.service.recon.service.BoaBillTaskService;
import org.activiti.engine.IdentityService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.activiti.engine.impl.persistence.entity.ProcessDefinitionEntity;
import org.activiti.engine.impl.pvm.process.ActivityImpl;
import org.activiti.engine.runtime.ProcessInstance;
import org.activiti.engine.task.Task;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 
 *
 * @author daoq.c
 * @date 2021-05-13 14:48:06
 */
@Service
public class BoaBillTaskServiceImpl extends ServiceImpl<BoaBillTaskMapper, BoaBillTask> implements BoaBillTaskService {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private TaskService taskService;

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private IdentityService identityService;

    @Autowired
    private RepositoryService repositoryService;

    @Override
    public BoaBillTask saveTask(String eventId, String bizSysId, String boaDate) {
        BoaBillTask boaBillTask = new BoaBillTask();
        boaBillTask.setId(sequence.nextNo());
        boaBillTask.setEventId(eventId);
        boaBillTask.setBizSysId(bizSysId);
        boaBillTask.setBoaDate(boaDate);
        // 初始状态
        boaBillTask.setState(BoaTaskEnum.INIT.getStatus());
        LocalDateTime currentTime = LocalDateTime.now();
        boaBillTask.setCreateTime(currentTime);
        boaBillTask.setUpdateTime(currentTime);
		super.save(boaBillTask);
        return boaBillTask;
    }

    @Override
    public Page<BoaBillTask> pageList(Page page, BoaBillTask boaBillTask) {
        QueryWrapper queryWrapper=new QueryWrapper();
        queryWrapper.eq(boaBillTask.getEventId()!=null,"event_id",boaBillTask.getEventId())
        .eq(boaBillTask.getBizSysId()!=null,"biz_sys_id",boaBillTask.getBizSysId())
        .eq(boaBillTask.getState()!=null,"state",boaBillTask.getState()).orderByDesc("id");
        return page(page,queryWrapper);
    }

	@Override
	public void updateTask(String id, String state) {
		baseMapper.updateTask(id, state);
	}

    @Override
    public BoaBillTaskDto getTaskById(String id) {

        Task task = taskService.createTaskQuery().processInstanceBusinessKey(id).singleResult();
        ProcessInstance pi = runtimeService.createProcessInstanceQuery().processInstanceId(task.getProcessInstanceId())
                .singleResult();

        String businessKey = pi.getBusinessKey();
//        if (StrUtil.isNotBlank(businessKey)) {
//            businessKey = businessKey.split("_")[1];
//        }

        List<String> comeList = findOutFlagListByTaskId(task, pi);
        BoaBillTask recheckBill = baseMapper.selectById(businessKey);

        BoaBillTaskDto boaBillTaskDto = new BoaBillTaskDto();
        BeanUtils.copyProperties(recheckBill, boaBillTaskDto);
        boaBillTaskDto.setTaskId(id);
        boaBillTaskDto.setTime(task.getCreateTime());
        boaBillTaskDto.setFlagList(comeList);
        return boaBillTaskDto;
    }

    private List<String> findOutFlagListByTaskId(Task task, ProcessInstance pi) {
        // 查询ProcessDefinitionEntiy对象
        ProcessDefinitionEntity processDefinitionEntity = (ProcessDefinitionEntity) repositoryService
                .getProcessDefinition(task.getProcessDefinitionId());

        ActivityImpl activityImpl = processDefinitionEntity.findActivity(pi.getActivityId());
        // 获取当前活动完成之后连线的名称
        List<String> nameList = activityImpl.getOutgoingTransitions().stream().map(pvm -> {
            String name = (String) pvm.getProperty("name");
            return StrUtil.isNotBlank(name) ? name : "";
        }).collect(Collectors.toList());
        return nameList;
    }

    @Override
    public List<BoaBillTask> findBoaBillTasks(String bizSysId, String boaDate, String eventType) {
        return baseMapper.findAll(bizSysId, boaDate, eventType);
    }
}
