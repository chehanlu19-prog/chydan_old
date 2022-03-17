package com.sunyard.woopay.service.recon.schedule;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.recon.service.ReProcessLogService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * 对账数据同步
 */
@Slf4j
@Service
public class DataSynchronizationSchedule {

	@Autowired
	private ReProcessLogService reProcessLogService;

	@XxlJob("DataSynchronizationHandler")
	public void dataSynchronization(){
		try {
			log.info("====》执行数据同步");
			String param = XxlJobHelper.getJobParam(); // 获取参数
			String startTime = readTime(param, "startTime");
			String endTime = readTime(param, "endTime");
			reProcessLogService.processLogStart(startTime,endTime,param);
		} catch (Exception e){
			e.printStackTrace();
		}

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
