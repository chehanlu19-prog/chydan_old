package com.sunyard.woopay.service.recon.manager;

import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.recon.entity.ErrorReconciliationStatistics;
import com.sunyard.woopay.service.recon.service.BoaResultDetailService;
import com.sunyard.woopay.service.recon.service.ErrorReconciliationStatisticsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * @author wd
 * @program: woopay
 * @description: 统计业务处理
 * @date 2021-05-26 14:29:00
 * @Version 1.0
 */
@Slf4j
@Service
public class StatisticsManager {

	@Autowired
	private BoaResultDetailService boaResultDetailService;

	@Autowired
	private ErrorReconciliationStatisticsService errorReconciliationStatisticsService;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	public void statisticsBoaResult(String eventId, String boaId, String boaDate) {
		//1.统计差错对账数据
		ErrorReconciliationStatistics errorReconciliationStatistics = boaResultDetailService.statisticsBoaResult(eventId,boaId,boaDate);
		if(errorReconciliationStatistics == null){
			log.error("差错对账统计出现错误！");
			return;
		}
		if(errorReconciliationStatistics.getEventId() == null){
			log.error("所要统计的流程对账数据不存在！");
			return;
		}
		//2.组装完善统计数据
		errorReconciliationStatistics = pageErrorReconciliationStatistics(errorReconciliationStatistics,boaDate);
		//3.将统计数据记录入库
		errorReconciliationStatisticsService.save(errorReconciliationStatistics);
		log.info("事件id{},进程id{},对账日期{}的差错统计完毕！",eventId,boaId,boaDate);
	}

	private ErrorReconciliationStatistics pageErrorReconciliationStatistics(ErrorReconciliationStatistics errorReconciliationStatistics, String boaDate) {
		errorReconciliationStatistics.setId(sequence.nextNo());
		errorReconciliationStatistics.setStatisticsTime(LocalDateTime.now());
		return errorReconciliationStatistics;
	}
}
