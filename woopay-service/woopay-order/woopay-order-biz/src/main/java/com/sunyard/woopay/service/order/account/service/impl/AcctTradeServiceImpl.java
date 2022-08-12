package com.sunyard.woopay.service.order.account.service.impl;

import com.sunyard.woopay.common.core.constant.enums.AcctAmtTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctDrctnEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctTrxScenesEnum;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.entity.AcctLogTrade;
import com.sunyard.woopay.data.mapper.AcctInfoElecBookMapper;
import com.sunyard.woopay.data.mapper.AcctInfoMainMapper;
import com.sunyard.woopay.data.mapper.AcctLogTradeMapper;
import com.sunyard.woopay.service.order.account.service.AcctTradeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 记账交易
 *
 * @author daoq.c
 * @date 2021-12-9 10:23:16
 */
@Service
public class AcctTradeServiceImpl implements AcctTradeService {

    @Autowired
    private AcctInfoMainMapper acctInfoMainMapper;

    @Autowired
    private AcctInfoElecBookMapper acctInfoElecBookMapper;

    @Autowired
    private AcctLogTradeMapper acctLogTradeMapper;

    @Override
    @Transactional
    public void trade(AcctLogTrade acctLogTrade, AcctInfoMain acctInfoMain, AcctInfoElecBook acctInfoElecBook) {
        List<AcctInfoMain> acctInfoMainList = new ArrayList<>();
        List<AcctInfoElecBook> acctInfoElecBookList = new ArrayList<>();
        if(StringUtils.equals(acctLogTrade.getAcctDrctn(), AcctDrctnEnum.IN.getCode())){
            // 电子账户入账
            acctInfoMain.setUsableAmt(acctLogTrade.getAcctAmt());
            acctInfoMainList.add(acctInfoMain);
            acctInfoMainMapper.updateUsableAmtIn(acctInfoMainList);
            // 电子账簿入账
            acctInfoElecBook.setUsableAmt(acctLogTrade.getAcctAmt());
            acctInfoElecBookList.add(acctInfoElecBook);
            acctInfoElecBookMapper.updateUsableAmtIn(acctInfoElecBookList);
            acctLogTrade.setAcctDrctn(AcctDrctnEnum.IN.getCode());
        } else {
            // 电子账户出账
            acctInfoMain.setUsableAmt(acctLogTrade.getAcctAmt());
            acctInfoMainList.add(acctInfoMain);
            acctInfoMainMapper.updateUsableAmtOut(acctInfoMainList);
            // 电子账簿出账
            acctInfoElecBook.setUsableAmt(acctLogTrade.getAcctAmt());
            acctInfoElecBookList.add(acctInfoElecBook);
            if(AcctTrxScenesEnum.WITHDRAWAL.getCode().equals(acctLogTrade.getTrxScenes())){
                acctInfoElecBookMapper.updateFreeAmtOut(acctInfoElecBook);
            }else {
                acctInfoElecBookMapper.updateUsableAmtOut(acctInfoElecBookList);
            }
            acctLogTrade.setAcctDrctn(AcctDrctnEnum.OUT.getCode());
        }
        LocalDateTime currentTime = LocalDateTime.now();
        acctLogTrade.setCreatedTime(currentTime);
        acctLogTrade.setUpdatedTime(currentTime);
        acctLogTrade.setAcctAmtType(AcctAmtTypeEnum.USABLE.getCode());
        acctLogTradeMapper.insert(acctLogTrade);
    }
}
