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

import com.sunyard.woopay.service.recon.dto.BoaBillTaskDto;
import com.sunyard.woopay.service.recon.entity.BoaBillTask;
import org.activiti.engine.runtime.ProcessInstance;
import org.activiti.engine.task.Task;

import java.io.InputStream;
import java.util.Map;

/**
 * @author woopay
 * @date 2018/9/25
 */
public interface ProcessService {

	/**
	 * 启动对账流程
	 * @param boaBillTask
	 * @return
	 */
	ProcessInstance startProcess(BoaBillTask boaBillTask);

	/**
	 * 根据流程实例ID获取任务
	 * @param processInstanceId
	 * @return
	 */
	Task queryActiveTask(String processInstanceId);

	/**
	 * 完成任务
	 * @param processInstanceId
	 * @param variables
	 * @return
	 */
	Boolean complete(String processInstanceId, Map<String, Object> variables);

	/**
	 * 更新状态
	 * @param status
	 * @param procDefId
	 * @return
	 */
	Boolean updateStatus(String status, String procDefId);

	/**
	 * 提交任务
	 * @param boaBillTaskDto
	 * @return
	 */
	void submitTask(BoaBillTaskDto boaBillTaskDto);


	/**
	 * 追踪图片节点
	 * @param id
	 * @return
	 */
	InputStream viewByTaskId(String id);

}
