package com.sunyard.woopay.service.recon.task;

import com.sunyard.woopay.service.recon.entity.BoaBillTask;
import com.sunyard.woopay.service.recon.entity.BoaEvent;
import com.sunyard.woopay.service.recon.enums.BizException;
import com.sunyard.woopay.service.recon.enums.ParamException;
import com.sunyard.woopay.service.recon.exception.BoaException;
import com.sunyard.woopay.service.recon.handler.BoaBillHandlerService;
import com.sunyard.woopay.service.recon.rabbitmq.RabbitService;
import com.sunyard.woopay.service.recon.service.BillDataDownloadService;
import com.sunyard.woopay.service.recon.service.BoaBillTaskService;
import com.sunyard.woopay.service.recon.service.BoaEventService;
import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.JavaDelegate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

;

/**
 * @Author: daoq.c
 * @DateTime: 2021/5/11 0011 17:00
 * @Description: 对账单下载
 */
@Slf4j
@Service("billDownloadServiceTask")
public class BillDownloadServiceTask implements JavaDelegate {

	@Autowired
	private RabbitService rabbitService;

    @Autowired
    private BoaBillTaskService boaBillTaskService;

    @Autowired
    private BoaEventService boaEventService;

	@Autowired
	private BillDataDownloadService billDataDownloadService;

	@Autowired
	private BoaBillHandlerService boaBillHandlerService;

	/**
	 * 业务代码
	 * @param delegateExecution
	 * @throws Exception
	 */
	@Override
    public void execute(DelegateExecution delegateExecution) throws Exception {
		log.info("==========Download Bill===========");
		log.info("开始执行对账单下载");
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
		// 下载支付通道端对账单
		billDataDownloadService.downloadBill(boaEvent, boaBillTask);

		// 下载系统平台端交易订单数据
		boaBillHandlerService.handlerPlatOrder(boaEvent, boaBillTask);

		// 任务执行完成，执行下一节点
		Map<String, Object> data = new HashMap<>();
		data.put("processInstanceId", delegateExecution.getProcessInstanceId());
		data.put("processId", boaBillTask.getId());
		data.put("tag", "对账单下载");
		rabbitService.sendTaskMsg(data);
	}
}
