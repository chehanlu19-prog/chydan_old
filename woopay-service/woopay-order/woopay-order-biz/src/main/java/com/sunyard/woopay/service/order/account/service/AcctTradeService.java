package com.sunyard.woopay.service.order.account.service;

import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.entity.AcctLogTrade;

/**
 * 记账交易
 *
 * @author daoq.c
 * @date 2021-12-9 10:23:16
 */
public interface AcctTradeService {

    /**
     * 记账
     * @param acctLogTrade
     * @param acctInfoMain
     * @param acctInfoElecBook
     */
    void trade(AcctLogTrade acctLogTrade, AcctInfoMain acctInfoMain, AcctInfoElecBook acctInfoElecBook);
}
