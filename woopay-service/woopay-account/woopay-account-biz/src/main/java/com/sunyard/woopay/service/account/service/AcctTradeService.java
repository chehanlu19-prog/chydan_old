package com.sunyard.woopay.service.account.service;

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
     * 支付
     * @param acctLogTrade
     * @param acctInfoMain
     * @param acctInfoElecBook
     */
    void pay(AcctLogTrade acctLogTrade, AcctInfoMain acctInfoMain, AcctInfoElecBook acctInfoElecBook);

    /**
     * 退款
     * @param acctLogTrade
     * @param acctInfoMain
     * @param acctInfoElecBook
     */
    void refund(AcctLogTrade acctLogTrade, AcctInfoMain acctInfoMain, AcctInfoElecBook acctInfoElecBook);

    /**
     * 提现
     * @param acctLogTrade
     * @param acctInfoMain
     * @param acctInfoElecBook
     */
    void withdrawal(AcctLogTrade acctLogTrade, AcctInfoMain acctInfoMain, AcctInfoElecBook acctInfoElecBook);

    /**
     * 充值
     * @param acctLogTrade
     * @param acctInfoMain
     * @param acctInfoElecBook
     */
    void recharge(AcctLogTrade acctLogTrade, AcctInfoMain acctInfoMain, AcctInfoElecBook acctInfoElecBook);
}
