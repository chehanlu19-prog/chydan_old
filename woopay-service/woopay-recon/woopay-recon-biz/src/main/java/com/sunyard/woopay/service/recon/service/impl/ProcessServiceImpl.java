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

import com.sunyard.woopay.common.core.constant.enums.ProcessStatusEnum;
import com.sunyard.woopay.service.recon.dto.BoaBillTaskDto;
import com.sunyard.woopay.service.recon.entity.BoaBillTask;
import com.sunyard.woopay.service.recon.mapper.BoaBillTaskMapper;
import com.sunyard.woopay.service.recon.service.ProcessService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.activiti.bpmn.model.BpmnModel;
import org.activiti.engine.*;
import org.activiti.engine.history.HistoricActivityInstance;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.impl.cfg.ProcessEngineConfigurationImpl;
import org.activiti.engine.impl.context.Context;
import org.activiti.engine.runtime.ProcessInstance;
import org.activiti.engine.task.Task;
import org.activiti.image.ProcessDiagramGenerator;
import org.activiti.spring.ProcessEngineFactoryBean;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author woopay
 * @date 2018/9/25
 */
@Slf4j
@Service
@AllArgsConstructor
public class ProcessServiceImpl implements ProcessService {

	private final BoaBillTaskMapper boaBillTaskMapper;

	private final TaskService taskService;

	private final RuntimeService runtimeService;

	private final RepositoryService repositoryService;

	private final HistoryService historyService;

	private final ProcessEngineFactoryBean processEngine;

	/**
	 * 启动对账流程
	 * @param boaBillTask
	 * @return
	 */
	@Override
	public ProcessInstance startProcess(BoaBillTask boaBillTask) {
		String businessKey = boaBillTask.getId();
		ProcessInstance processInstance = runtimeService
				.startProcessInstanceByKeyAndTenantId("BoaSercviceTask", businessKey, "1");
		log.info("启动对账任务流程，ProcessInstanceId：{}", processInstance.getProcessInstanceId());
		return processInstance;
	}

	/**
	 * 根据流程实例id，查询任务
	 * @param processInstanceId
	 * @return
	 */
	@Override
	public Task queryActiveTask(String processInstanceId) {
		Task task = taskService.createTaskQuery()
				.processInstanceId(processInstanceId)
				.active()
				.singleResult();
		return task;
	}

	/**
	 * 完成任务
	 * @param processInstanceId
	 * @param variables
	 * @return
	 */
	@Override
	public Boolean complete(String processInstanceId, Map<String, Object> variables) {
		ProcessEngine processEngine = ProcessEngines.getDefaultProcessEngine();
		Task task = processEngine.getTaskService()
				.createTaskQuery()
				.processInstanceId(processInstanceId)
				.active()
				.singleResult();
		processEngine.getTaskService().complete(task.getId(), variables);

		return Boolean.TRUE;
	}

	/**
	 * 更新状态
	 * @param status
	 * @param procDefId
	 * @return
	 */
	@Override
	public Boolean updateStatus(String status, String procDefId) {
		if (ProcessStatusEnum.ACTIVE.getStatus().equals(status)) {
			repositoryService.activateProcessDefinitionById(procDefId, true, null);
		}
		else if (ProcessStatusEnum.SUSPEND.getStatus().equals(status)) {
			repositoryService.suspendProcessDefinitionById(procDefId, true, null);
		}
		return Boolean.TRUE;
	}

	@Async
	@Override
	public void submitTask(BoaBillTaskDto boaBillTaskDto) {

		String boaId = boaBillTaskDto.getId();
		Task task = taskService.createTaskQuery().processInstanceBusinessKey(boaId).singleResult();
		if(null == task){
			BoaBillTask boaBillTask = boaBillTaskMapper.selectById(boaId);
			ProcessInstance processInstance = this.startProcess(boaBillTask);
			task = taskService
					.createTaskQuery()
					.processInstanceId(processInstance.getProcessInstanceId())
					.singleResult();
		}
		Map<String, Object> variables = new HashMap<>(4);
		variables.put("flag", boaBillTaskDto.getTaskFlag());
		taskService.complete(task.getId(), variables);
	}

	/**
	 * 追踪图片节点
	 * @param id
	 */
	@Override
	public InputStream viewByTaskId(String id) {

		// 使用当前任务ID，获取当前任务对象
		/*Task task = taskService.createTaskQuery().processInstanceBusinessKey(id).singleResult();
		String processInstanceId = id;
		if(!(task ==null)){
			processInstanceId = task.getProcessInstanceId();
		}*/

		ProcessInstance processInstance = runtimeService.createProcessInstanceQuery()
				.processInstanceBusinessKey(id).singleResult();
		HistoricProcessInstance historicProcessInstance = historyService.createHistoricProcessInstanceQuery()
				.processInstanceBusinessKey(id).singleResult();
		String processDefinitionId = null;
		List<String> executedActivityIdList = new ArrayList<>();
		if (processInstance != null) {
			processDefinitionId = processInstance.getProcessDefinitionId();
			executedActivityIdList = this.runtimeService.getActiveActivityIds(processInstance.getId());
		} else if (historicProcessInstance != null) {
			processDefinitionId = historicProcessInstance.getProcessDefinitionId();
			executedActivityIdList = historyService.createHistoricActivityInstanceQuery()
					.processDefinitionId(processDefinitionId).orderByHistoricActivityInstanceId().asc().list().stream()
					.map(HistoricActivityInstance::getActivityId).collect(Collectors.toList());
		}

		BpmnModel bpmnModel = repositoryService.getBpmnModel(processDefinitionId);
		ProcessEngineConfiguration processEngineConfiguration = processEngine.getProcessEngineConfiguration();
		Context.setProcessEngineConfiguration((ProcessEngineConfigurationImpl) processEngineConfiguration);
		ProcessDiagramGenerator diagramGenerator = processEngineConfiguration.getProcessDiagramGenerator();

		return diagramGenerator.generateDiagram(bpmnModel, "png", executedActivityIdList, Collections.emptyList(),
				processEngine.getProcessEngineConfiguration().getActivityFontName(),
				processEngine.getProcessEngineConfiguration().getLabelFontName(), "宋体", null, 1.0);

	}

}
