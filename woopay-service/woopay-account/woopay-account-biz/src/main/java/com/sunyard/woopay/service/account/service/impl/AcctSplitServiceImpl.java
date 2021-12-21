package com.sunyard.woopay.service.account.service.impl;

import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.entity.AcctLogTrade;
import com.sunyard.woopay.data.mapper.AcctInfoElecBookMapper;
import com.sunyard.woopay.data.mapper.AcctInfoMainMapper;
import com.sunyard.woopay.data.mapper.AcctLogTradeMapper;
import com.sunyard.woopay.service.account.service.AcctSplitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 分账
 *
 * @author daoq.c
 * @date 2021-12-9 10:23:16
 */
@Service
public class AcctSplitServiceImpl implements AcctSplitService {

    @Autowired
    private AcctInfoMainMapper acctInfoMainMapper;

    @Autowired
    private AcctInfoElecBookMapper acctInfoElecBookMapper;

    @Autowired
    private AcctLogTradeMapper acctLogTradeMapper;

    @Override
    @Transactional
    public void spilt(List<AcctLogTrade> acctLogTradeList,
                      List<AcctInfoMain> inMainList, List<AcctInfoMain> outMainList,
                      List<AcctInfoElecBook> inBookList, List<AcctInfoElecBook> outBookList) {
        acctInfoMainMapper.updateUsableAmtIn(inMainList);
        acctInfoMainMapper.updateUsableAmtOut(outMainList);
        acctInfoElecBookMapper.updateUsableAmtIn(inBookList);
        acctInfoElecBookMapper.updateUsableAmtOut(outBookList);
        LocalDateTime currentTime = LocalDateTime.now();
        for(AcctLogTrade acctLogTrade : acctLogTradeList){
            acctLogTrade.setAcctDate(DateUtils.getDate());
            acctLogTrade.setCreatedTime(currentTime);
            acctLogTrade.setUpdatedTime(currentTime);
        }
        acctLogTradeMapper.insertBatchSomeColumn(acctLogTradeList);
    }
}
