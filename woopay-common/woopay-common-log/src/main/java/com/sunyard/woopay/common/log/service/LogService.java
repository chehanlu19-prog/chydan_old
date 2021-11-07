package com.sunyard.woopay.common.log.service;

import com.sunyard.woopay.service.calc.entity.MajorEventLog;
import com.sunyard.woopay.service.calc.entity.RiskManageErrorLog;

/**
 * @author wd
 * @program: woopay
 * @description:
 * @date 2021-07-20 14:10:14
 * @Version 1.0
 */
public interface LogService {

	void save (MajorEventLog majorEventLog);

	void saveRiskManageErrorLog (RiskManageErrorLog riskManageErrorLog);
}
