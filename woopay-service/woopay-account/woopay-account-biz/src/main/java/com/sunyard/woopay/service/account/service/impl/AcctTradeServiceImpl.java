package com.sunyard.woopay.service.account.service.impl;

import com.sunyard.woopay.common.core.constant.enums.AcctAmtTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctDrctnEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctTrxScenesEnum;
import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.entity.AcctLogTrade;
import com.sunyard.woopay.data.mapper.AcctInfoElecBookMapper;
import com.sunyard.woopay.data.mapper.AcctInfoMainMapper;
import com.sunyard.woopay.data.mapper.AcctLogTradeMapper;
import com.sunyard.woopay.service.account.service.AcctTradeService;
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
    public void pay(AcctLogTrade acctLogTrade, AcctInfoMain acctInfoMain, AcctInfoElecBook acctInfoElecBook) {
        // 电子账户
        List<AcctInfoMain> acctInfoMainList = new ArrayList<>();
        acctInfoMain.setUsableAmt(acctLogTrade.getAcctAmt());
        acctInfoMainList.add(acctInfoMain);
        acctInfoMainMapper.updateUsableAmtIn(acctInfoMainList);
        // 电子账簿
        List<AcctInfoElecBook> acctInfoElecBookList = new ArrayList<>();
        acctInfoElecBook.setUsableAmt(acctLogTrade.getAcctAmt());
        acctInfoElecBookList.add(acctInfoElecBook);
        acctInfoElecBookMapper.updateUsableAmtIn(acctInfoElecBookList);
        // 账务流水
        LocalDateTime currentTime = LocalDateTime.now();
        acctLogTrade.setCreatedTime(currentTime);
        acctLogTrade.setUpdatedTime(currentTime);
        acctLogTrade.setAcctDrctn(AcctDrctnEnum.IN.getCode());
        acctLogTrade.setTrxScenes(AcctTrxScenesEnum.PAY.getCode());
        acctLogTrade.setAcctAmtType(AcctAmtTypeEnum.USABLE.getCode());
        acctLogTradeMapper.insert(acctLogTrade);
    }

    @Override
    @Transactional
    public void refund(AcctLogTrade acctLogTrade, AcctInfoMain acctInfoMain, AcctInfoElecBook acctInfoElecBook) {
        // 电子账户
        List<AcctInfoMain> acctInfoMainList = new ArrayList<>();
        acctInfoMainList.add(acctInfoMain);
        acctInfoMain.setUsableAmt(acctLogTrade.getAcctAmt());
        acctInfoMainMapper.updateUsableAmtOut(acctInfoMainList);
        // 电子账簿
        List<AcctInfoElecBook> acctInfoElecBookList = new ArrayList<>();
        acctInfoElecBook.setUsableAmt(acctLogTrade.getAcctAmt());
        acctInfoElecBookList.add(acctInfoElecBook);
        acctInfoElecBookMapper.updateUsableAmtOut(acctInfoElecBookList);
        // 账务流水
        LocalDateTime currentTime = LocalDateTime.now();
        acctLogTrade.setCreatedTime(currentTime);
        acctLogTrade.setUpdatedTime(currentTime);
        acctLogTrade.setAcctDrctn(AcctDrctnEnum.OUT.getCode());
        acctLogTrade.setTrxScenes(AcctTrxScenesEnum.REFUND.getCode());
        acctLogTrade.setAcctAmtType(AcctAmtTypeEnum.USABLE.getCode());
        acctLogTradeMapper.insert(acctLogTrade);
    }

    @Override
    @Transactional
    public void withdrawal(AcctLogTrade acctLogTrade, AcctInfoMain acctInfoMain, AcctInfoElecBook acctInfoElecBook) {
        // 电子账户（可用）
        List<AcctInfoMain> acctInfoMainList = new ArrayList<>();
        acctInfoMain.setUsableAmt(acctLogTrade.getAcctAmt());
        acctInfoMainList.add(acctInfoMain);
        acctInfoMainMapper.updateUsableAmtOut(acctInfoMainList);
        // 电子账簿（可用）
        List<AcctInfoElecBook> acctInfoElecBookList = new ArrayList<>();
        acctInfoElecBook.setUsableAmt(acctLogTrade.getAcctAmt());
        acctInfoElecBookList.add(acctInfoElecBook);
        acctInfoElecBookMapper.updateUsableAmtOut(acctInfoElecBookList);
        // 账务流水
        LocalDateTime currentTime = LocalDateTime.now();
        acctLogTrade.setCreatedTime(currentTime);
        acctLogTrade.setUpdatedTime(currentTime);
        acctLogTrade.setTrxScenes(AcctTrxScenesEnum.PAY.getCode());
        acctLogTrade.setAcctDrctn(AcctDrctnEnum.OUT.getCode());
        acctLogTrade.setAcctAmtType(AcctAmtTypeEnum.USABLE.getCode());
        acctLogTradeMapper.insert(acctLogTrade);
    }

    @Override
    @Transactional
    public void recharge(AcctLogTrade acctLogTrade, AcctInfoMain acctInfoMain, AcctInfoElecBook acctInfoElecBook) {
        // 电子账户
        List<AcctInfoMain> acctInfoMainList = new ArrayList<>();
        acctInfoMain.setUsableAmt(acctLogTrade.getAcctAmt());
        acctInfoMainList.add(acctInfoMain);
        acctInfoMainMapper.updateUsableAmtIn(acctInfoMainList);
        // 电子账簿
        List<AcctInfoElecBook> acctInfoElecBookList = new ArrayList<>();
        acctInfoElecBook.setUsableAmt(acctLogTrade.getAcctAmt());
        acctInfoElecBookList.add(acctInfoElecBook);
        acctInfoElecBookMapper.updateUsableAmtIn(acctInfoElecBookList);
        // 账务流水
        LocalDateTime currentTime = LocalDateTime.now();
        acctLogTrade.setCreatedTime(currentTime);
        acctLogTrade.setUpdatedTime(currentTime);
        acctLogTrade.setAcctDrctn(AcctDrctnEnum.IN.getCode());
        acctLogTrade.setTrxScenes(AcctTrxScenesEnum.RECHARGE.getCode());
        acctLogTrade.setAcctAmtType(AcctAmtTypeEnum.USABLE.getCode());
        acctLogTradeMapper.insert(acctLogTrade);
    }
}
