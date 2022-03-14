package com.sunyard.woopay.service.recon.schedule;

import com.sunyard.woopay.service.recon.service.AccountingStatisticsService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class StatisticsSchedule {

	@Autowired
	private AccountingStatisticsService accountingStatisticsService;

	@XxlJob("AccountStatisticsHandler")
	public void accountStatistics(){
		log.info("======>开始进行账务统计");
		accountingStatisticsService.accountStatistics();
	}
}
