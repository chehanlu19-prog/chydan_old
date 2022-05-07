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

package com.sunyard.woopay.data.mapper;

import com.sunyard.woopay.common.data.datascope.WoopayBaseMapper;
import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.data.po.CollectionPo;
import com.sunyard.woopay.data.po.ElecBookPo;
import com.sunyard.woopay.data.uidto.AcctInfoMainBookDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 电子账簿信息表
 *
 * @author daoq.c
 * @date 2021-11-23 21:25:41
 */
@Mapper
public interface AcctInfoElecBookMapper extends WoopayBaseMapper<AcctInfoElecBook> {

    /**
     * 在途余额进账
     *
     * @param acctInfoElecBookList
     */
    void updatePendAmtIn(List<AcctInfoElecBook> acctInfoElecBookList);

    /**
     * 在途余额出账
     *
     * @param acctInfoElecBookList
     */
    void updatePendAmtOut(List<AcctInfoElecBook> acctInfoElecBookList);

    /**
     * 可用余额进账
     *
     * @param acctInfoElecBookList
     * @return
     */
    int updateUsableAmtIn(List<AcctInfoElecBook> acctInfoElecBookList);

    /**
     * 可用余额出账
     *
     * @param acctInfoElecBookList
     * @return
     */
    int updateUsableAmtOut(List<AcctInfoElecBook> acctInfoElecBookList);

    List<AcctInfoMainBookDto> pageInfoBook(@Param("acctNo") String acctNo);

    /**
     * 根据账户号，账簿类型查询唯一电子账簿
     *
     * @param acctNo
     * @param bookType
     * @return
     */
    ElecBookPo queryElecBook(@Param("acctNo") String acctNo, @Param("bookType") String bookType);

    /**
     * 退款分账，查询统计（余额账簿+退款备付金账簿+在途账簿）可用余额
     * @param acctNo
     * @return
     */
    CollectionPo countRefundAmt(@Param("acctNo") String acctNo);

    int quotaChangeByElecFreeze(@Param("bookNo")String bookNo,@Param("changeAmount")BigDecimal changeAmount);

    int releaseChangeByElecFreeze(@Param("bookNo")String bookNo,@Param("changeAmount")BigDecimal changeAmount);

    /**
     * 营销账簿冻结入账
     * @param info
     */
    void updateFreeAmtIn(@Param("info")AcctInfoElecBook info);

    /**
     * 营销账簿冻结出账
     * @param info
     */
    void updateFreeAmtOut(@Param("info")AcctInfoElecBook info);
}
