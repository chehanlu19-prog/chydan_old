package com.sunyard.woopay.service.recon.task;

import com.sunyard.woopay.service.recon.entity.BoaBillTask;
import com.sunyard.woopay.service.recon.entity.BoaEvent;
import com.sunyard.woopay.service.recon.enums.BizException;
import com.sunyard.woopay.service.recon.enums.ParamException;
import com.sunyard.woopay.service.recon.exception.BoaException;
import com.sunyard.woopay.service.recon.rabbitmq.RabbitService;
import com.sunyard.woopay.service.recon.service.BillDataAnalysisService;
import com.sunyard.woopay.service.recon.service.BoaBillTaskService;
import com.sunyard.woopay.service.recon.service.BoaEventService;
import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.JavaDelegate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @Author: daoq.c
 * @DateTime: 2021/5/11 0011 17:00
 * @Description: 对账单解析
 */
@Slf4j
@Service("billAnalysisServiceTask")
public class BillAnalysisServiceTask implements JavaDelegate {

	@Autowired
	private RabbitService rabbitService;

	@Autowired
	private BoaBillTaskService boaBillTaskService;

	@Autowired
	private BoaEventService boaEventService;

	@Autowired
	private BillDataAnalysisService billDataAnalysisService;

	@Override
    public void execute(DelegateExecution delegateExecution) throws Exception {
		log.info("==========Analysis Bill===========");
        log.info("开始执行对账数据解析");
		// 查询对账任务
		BoaBillTask boaBillTask = boaBillTaskService.getById(delegateExecution.getProcessBusinessKey());
		if(null == boaBillTask){
			throw new BoaException(BizException.ILLEGAL_BOA_TASK);
		}
		// 查询对账事件相关配置
		BoaEvent boaEvent = boaEventService.findOne(boaBillTask.getEventId());
		if(null == boaEvent){
			throw new BoaException(ParamException.ILLEGAL_EVENT_ID);
		}

		// 解析对账数据
		billDataAnalysisService.billAnalysis(boaEvent, boaBillTask);

		// 完成，跳转至下一节点
		Map<String, Object> data = new HashMap<>();
		data.put("processInstanceId", delegateExecution.getProcessInstanceId());
		data.put("processId", boaBillTask.getId());
		data.put("tag", "对账单解析数据内容");
		rabbitService.sendTaskMsg(data);
    }
}
