package com.sunyard.woopay.service.recon.schedule;

import com.sunyard.woopay.service.recon.service.AgencyStatementService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AgencyStatementSchedule {

	@Autowired
	private AgencyStatementService agencyStatementService;

	@XxlJob("AgencyStatementHandler")
	public void agencyStatement(){
		log.info("=========>开始进行对账单生成");
		agencyStatementService.agencyStatementGeneration();
	}
}
