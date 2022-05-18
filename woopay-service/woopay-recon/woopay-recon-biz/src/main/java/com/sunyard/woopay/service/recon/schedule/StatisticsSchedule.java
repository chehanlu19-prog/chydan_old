package com.sunyard.woopay.service.recon.schedule;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.recon.service.AccountingStatisticsService;
import com.xxl.job.core.context.XxlJobHelper;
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
		String param = XxlJobHelper.getJobParam(); // 获取参数
		String billTime = readTime(param, "billTime");
		String reconTime = readTime(param, "reconTime");
		accountingStatisticsService.accountStatistics(billTime,reconTime);
	}

	private String readTime(String param, String time) {
		if (StringUtils.isEmpty(param)) {
			return null;
		}
		if (JSONUtil.isJson(param)) {
			return JSONUtil.parseObj(param).get(time, String.class);
		}
		return null;
	}
}
