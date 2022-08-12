package com.sunyard.woopay.service.order.account.service;

import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.entity.AcctLogTrade;

import java.util.List;

/**
 * 分账
 *
 * @author daoq.c
 * @date 2021-12-9 10:23:16
 */
public interface AcctSplitService {

    /**
     * 分账
     * @param acctLogTradeList
     * @param inMainList 入账电子账户
     * @param outMainList 出账电子账户
     * @param inBookList 入账电子账簿
     * @param outBookList 出账电子账簿
     */
    void spilt(List<AcctLogTrade> acctLogTradeList, List<AcctInfoMain> inMainList, List<AcctInfoMain> outMainList, List<AcctInfoElecBook> inBookList, List<AcctInfoElecBook> outBookList);

}
