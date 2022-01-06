package com.sunyard.woopay.common.log.service;

import com.sunyard.woopay.common.log.dto.MajorEventLogDto;
import com.sunyard.woopay.common.log.dto.RiskManageErrorLogDto;

/**
 * @author wd
 * @program: woopay
 * @description:
 * @date 2021-07-20 14:10:14
 * @Version 1.0
 */
public interface LogService {

    void save(MajorEventLogDto majorEventLog);

    void saveRiskManageErrorLog(RiskManageErrorLogDto riskManageErrorLog);
}
