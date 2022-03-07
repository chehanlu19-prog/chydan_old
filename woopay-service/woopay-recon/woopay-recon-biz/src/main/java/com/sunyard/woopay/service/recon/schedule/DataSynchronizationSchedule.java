package com.sunyard.woopay.service.recon.schedule;

import com.sunyard.woopay.service.recon.service.ReProcessLogService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * 对账数据同步
 */
@Slf4j
@Service
public class DataSynchronizationSchedule {

	@Autowired
	private ReProcessLogService reProcessLogService;

	@XxlJob("DataSynchronization")
	public void dataSynchronization(){
		reProcessLogService.processLogStart();
	}

}
