package com.sunyard.woopay.common.log.service.impl;

import com.sunyard.woopay.common.log.dto.MajorEventLogDto;
import com.sunyard.woopay.common.log.dto.RiskManageErrorLogDto;
import com.sunyard.woopay.common.log.service.LogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * @author wd
 * @program: woopay
 * @description: 日志记录实现类
 * @date 2021-07-20 14:11:11
 * @Version 1.0
 */
@Slf4j
@Service
public class LogServiceImpl implements LogService {

//    @Autowired
//    private TxnBaseFeign txnBaseFeign;

    @Override
    @Async
    public void save(MajorEventLogDto majorEventLog) {
//		txnBaseFeign.saveMajorEventLog(majorEventLog,SecurityConstants.FROM_IN);
    }

    @Override
    @Async
    public void saveRiskManageErrorLog(RiskManageErrorLogDto riskManageErrorLog) {
//        txnBaseFeign.saveRiskManageErrorLog(riskManageErrorLog, SecurityConstants.FROM_IN);
    }
}
