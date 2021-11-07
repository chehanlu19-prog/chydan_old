//package com.sunyard.woopay.service.boa.task;
//
//import com.sunyard.woopay.service.boa.rabbitmq.RabbitService;
//import com.sunyard.woopay.service.boa.service.BoaBillTaskService;
//import com.sunyard.woopay.service.boa.service.BoaEventService;
//import lombok.extern.slf4j.Slf4j;
//import org.activiti.engine.delegate.DelegateExecution;
//import org.activiti.engine.delegate.JavaDelegate;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.util.HashMap;
//import java.util.Map;
//
///**
// * @Author: daoq.c
// * @DateTime: 2021/5/11 0011 17:00
// * @Description: 对账结果文件生成（暂时不用）
// */
//@Slf4j
//@Service("billFileCreateServiceTask")
//public class BillFileCreateServiceTask implements JavaDelegate {
//
//	@Autowired
//	private RabbitService rabbitService;
//
//	@Autowired
//	private BoaBillTaskService boaBillTaskService;
//
//	@Autowired
//	private BoaEventService boaEventService;
//
//	/*@Autowired
//	private BillDataCreateFileService billDataCreateFileService;*/
//
//    @Override
//    public void execute(DelegateExecution delegateExecution) throws Exception {
//
//		/*log.info("开始执行对账文件生成");
//		// 查询对账任务
//		BoaBillTask boaBillTask = boaBillTaskService.getById(delegateExecution.getProcessBusinessKey());
//		if(null == boaBillTask){
//			throw new BoaException(BizException.ILLEGAL_BOA_TASK);
//		}
//		// 查询对账事件相关配置
//		BoaEvent boaEvent = boaEventService.findOne(boaBillTask.getEventId());
//		if(null == boaEvent){
//			throw new BoaException(ParamException.ILLEGAL_EVENT_ID);
//		}
//
//        // 生成对账文件
//		billDataCreateFileService.createBillFile(boaEvent, boaBillTask);*/
//
//		// 完成，跳转至下一节点
//		Map<String, Object> data = new HashMap<>();
//		data.put("processInstanceId", delegateExecution.getProcessInstanceId());
//		data.put("tag", "对账文件生成，^_^");
//		rabbitService.sendTaskMsg(data);
//    }
//}
