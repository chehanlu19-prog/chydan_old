package com.sunyard.woopay.service.recon;

import com.sunyard.woopay.service.recon.entity.BoaBillTask;
import com.sunyard.woopay.service.recon.entity.BoaEvent;
import com.sunyard.woopay.service.recon.enums.BizException;
import com.sunyard.woopay.service.recon.enums.ParamException;
import com.sunyard.woopay.service.recon.exception.BoaException;
import com.sunyard.woopay.service.recon.handler.BoaBillHandlerService;
import com.sunyard.woopay.service.recon.service.BillDataCreateFileService;
import com.sunyard.woopay.service.recon.service.BoaBillTaskService;
import com.sunyard.woopay.service.recon.service.BoaEventService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

/**
 * @author wd
 * @program: woopay
 * @description:
 * @date 2021-05-26 15:17:40
 * @Version 1.0
 */
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = WoopayReconApplication.class)
public class BillCreateTest {

	@Autowired
	private BillDataCreateFileService billDataCreateFileService;

	@Autowired
	private BoaBillTaskService boaBillTaskService;

	@Autowired
	private BoaEventService boaEventService;

	@Autowired
	private BoaBillHandlerService boaBillHandler;

	@Test
	public void test(){
		boaBillHandler.handlerPlatOrder(null, null);
	}

	@Test
	public void statisticsBoaResult(){

		String boaTaskId = "59772504058626048";
		// 查询对账任务
		BoaBillTask boaBillTask = boaBillTaskService.getById(boaTaskId);
		if(null == boaBillTask){
			throw new BoaException(BizException.ILLEGAL_BOA_TASK);
		}

		// 查询对账事件相关配置
		BoaEvent boaEvent = boaEventService.findOne(boaBillTask.getEventId());
		if(null == boaEvent){
			throw new BoaException(ParamException.ILLEGAL_EVENT_ID);
		}

		billDataCreateFileService.createBillFile(boaEvent, boaBillTask);

	}




}
