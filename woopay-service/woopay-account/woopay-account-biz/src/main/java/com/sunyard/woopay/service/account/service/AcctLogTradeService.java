/*
 *    Copyright (c) 2018-2025, woopay All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice,
 * this list of conditions and the following disclaimer.
 * Redistributions in binary form must reproduce the above copyright
 * notice, this list of conditions and the following disclaimer in the
 * documentation and/or other materials provided with the distribution.
 * Neither the name of the pig4cloud.com developer nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 * Author: woopay
 */

package com.sunyard.woopay.service.account.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.entity.AcctLogTrade;

/**
 * 账户流水表
 *
 * @author daoq.c
 * @date 2021-11-23 21:25:41
 */
public interface AcctLogTradeService extends IService<AcctLogTrade> {

    /**
     * 进账
     * @param acctLogTrade
     * @param acctInfoElecBook
     * @param acctInfoMain
     * @return
     */
    Boolean incomeAcctTrade(AcctLogTrade acctLogTrade, AcctInfoElecBook acctInfoElecBook, AcctInfoMain acctInfoMain);

    /**
     * 出账
     * @param acctLogTrade
     * @param acctInfoElecBook
     * @param acctInfoMain
     * @return
     */
    Boolean outAcctTrade(AcctLogTrade acctLogTrade, AcctInfoElecBook acctInfoElecBook, AcctInfoMain acctInfoMain);
}
