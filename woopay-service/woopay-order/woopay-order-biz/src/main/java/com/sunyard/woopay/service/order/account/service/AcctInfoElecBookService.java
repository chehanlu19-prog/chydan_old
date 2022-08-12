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

package com.sunyard.woopay.service.order.account.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.data.po.CollectionPo;
import com.sunyard.woopay.data.po.ElecBookPo;
import com.sunyard.woopay.data.uidto.AcctInfoMainBookDto;
import com.sunyard.woopay.service.order.dto.acct.TransElecDto;

import java.math.BigDecimal;
import java.util.List;

/**
 * 电子账簿信息表
 *
 * @author daoq.c
 * @date 2021-11-23 21:25:41
 */
public interface AcctInfoElecBookService extends IService<AcctInfoElecBook> {

    /**
     * 查询电子账簿
     * @param acctNo
     * @param bookType
     * @return
     */
    List<AcctInfoElecBook> findAll(String acctNo, String bookType);

    /**
     * 创建电子账簿
     * @param acctInfoElecBook
     * @return
     */
    Boolean insert(AcctInfoElecBook acctInfoElecBook);

    /**
     * 查询电子账簿
     * @param acctNo
     * @param bookType
     * @return
     */
    ElecBookPo queryElecBook(String acctNo, String bookType);

    /**
     * 根据账簿编号，查询账簿信息
     * @param bookNo
     * @return
     */
    AcctInfoElecBook findOne(String bookNo);

    /**
     * 退款分账，查询统计（余额账簿+退款备付金账簿+在途账簿）可用余额
     * @param acctNo
     * @return
     */
    CollectionPo countRefundAmt(String acctNo);


    R deleteInfo(String bookNo);

    R updateinfo(AcctInfoElecBook acctInfoElecBook);

    Boolean quotaChangeByElecFreeze(String bookNo, BigDecimal changeAmount);

    Boolean releaseAmount(String bookNo, BigDecimal changeAmount);

    /**
     * 账簿内划转
     * @param transElecDto
     * @return
     */
    R transElecBook(TransElecDto transElecDto);

    List<AcctInfoMainBookDto> pageInfoBook(String acctNo);
}
