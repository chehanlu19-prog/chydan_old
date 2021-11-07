package com.sunyard.woopay.service.recon.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.service.recon.entity.BoaBillTask;
import com.sunyard.woopay.service.recon.entity.BoaEvent;
import com.sunyard.woopay.service.recon.entity.BoaEventParamChannel;
import com.sunyard.woopay.service.recon.service.BoaBillTaskService;
import com.sunyard.woopay.service.recon.service.BoaEventTaskService;
import com.sunyard.woopay.service.recon.service.ProcessService;
import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.ProcessEngine;
import org.activiti.engine.ProcessEngines;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @Author: daoq.c
 * @DateTime: 2021/5/13 0013 20:04
 * @Description: TODO
 */
@Slf4j
@Service
public class BoaEventTaskServiceImpl implements BoaEventTaskService {

    @Autowired
    private ProcessService processService;

	@Autowired
	private BoaBillTaskService boaBillTaskService;

    @Async
    @Override
    public void execute(BoaEvent boaEvent, BoaEventParamChannel boaEventParamChannel, BoaBillTask boaBillTask) {
        log.info("Async 执行对账任务，task:{}", JSONObject.toJSON(boaBillTask));
        // 启动对账任务流程
        processService.startProcess(boaBillTask);
    }

    @Override
    public void complete(String billTaskId, String billTaskState, String flag, String processInstanceId) {
        // 更新对账任务状态
        boaBillTaskService.updateTask(billTaskId, billTaskState);
        Map<String, Object> variables = new HashMap<>(4);
        variables.put("flag", flag);
        ProcessEngine processEngine = ProcessEngines.getDefaultProcessEngine();
        Task task = processEngine.getTaskService()
                .createTaskQuery()
                .processInstanceId(processInstanceId)
                .singleResult();
        // 提交完成任务
        processEngine.getTaskService().complete(task.getId(), variables);
    }
}
