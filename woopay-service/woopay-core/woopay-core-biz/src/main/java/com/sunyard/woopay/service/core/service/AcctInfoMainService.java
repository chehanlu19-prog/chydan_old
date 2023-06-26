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

package com.sunyard.woopay.service.core.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.service.order.dto.req.account.AcctInfoMainBookDto;
import com.kuye.chydan.service.order.dto.req.account.AcctInfoMainDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.service.core.dto.req.AutoWithdrawReq;
import com.sunyard.woopay.service.core.dto.resp.AcctInfoRespDto;

/**
 * 账户信息表
 *
 * @author daoq.c
 * @date 2021-11-23 21:25:41
 */
public interface AcctInfoMainService {

    /**
     * 创建
     * @param acctInfoMain
     * @return
     */
    Boolean insert(AcctInfoMain acctInfoMain);

    com.kuye.chydan.common.core.constant.Page<AcctInfoMainDto> pageInfo(Page page, AcctInfoMainBookDto acctInfoMain);


    R<AcctInfoMainDto> findOne(String blngSrcId, String blngSrcTp, String galleryId, String outUserId);

	R<AcctInfoRespDto> queryAcctBanlance(String outUserId);

    NewApiRespDto getDetailAcct();

    Rresult nonWithdraw(AcctInfoMainDto acctInfoMain);

    Rresult getByAcctNo(String acctNo);

    Rresult updateAcct(AcctInfoMainDto acctInfoMain);

    Rresult removeAcct(String acctNo);

    NewApiRespDto autoWithdraw(AutoWithdrawReq req);
}
