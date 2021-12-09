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

import java.util.List;

/**
 * 账户信息表
 *
 * @author daoq.c
 * @date 2021-11-23 21:25:41
 */
public interface AcctInfoMainService extends IService<AcctInfoMain> {

    /**
     * 查询
     * @param blngSrcTp
     * @param blngSrcId
     * @param galleryId
     * @return
     */
    AcctInfoMain findOne(String blngSrcTp, String blngSrcId, String galleryId);

    /**
     * 创建
     * @param acctInfoMain
     * @return
     */
    Boolean insert(AcctInfoMain acctInfoMain);

    /**
     * 更新在途余额（入账）
     * @param acctInfoMainList
     */
    void updatePendAmtIn(List<AcctInfoMain> acctInfoMainList);

    /**
     * 更新在途余额（出账）
     * @param acctInfoMainList
     */
    void updatePendAmtOut(List<AcctInfoMain> acctInfoMainList);

    /**
     * 更新可用余额（入账）
     * @param acctInfoMainList
     */
    void updateUsableAmtIn(List<AcctInfoMain> acctInfoMainList);

    /**
     * 更新可用余额（出账）
     * @param acctInfoMainList
     * @return
     */
    void updateUsableAmtOut(List<AcctInfoMain> acctInfoMainList);
}
