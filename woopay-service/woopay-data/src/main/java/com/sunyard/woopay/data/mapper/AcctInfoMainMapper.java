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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.data.datascope.WoopayBaseMapper;
import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.uidto.AcctInfoMainBookDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 账户信息表
 *
 * @author daoq.c
 * @date 2021-11-23 21:25:41
 */
@Mapper
public interface AcctInfoMainMapper extends WoopayBaseMapper<AcctInfoMain> {

    /**
     * 在途余额进账
     * @param acctInfoMainList
     */
    void updatePendAmtIn(List<AcctInfoMain> acctInfoMainList);

    /**
     * 在途余额出账
     * @param acctInfoMainList
     */
    void updatePendAmtOut(List<AcctInfoMain> acctInfoMainList);

    /**
     * 可用余额进账
     * @param acctInfoMainList
     * @return
     */
    int updateUsableAmtIn(List<AcctInfoMain> acctInfoMainList);

    /**
     * 可用余额出账
     * @param acctInfoMainList
     * @return
     */
    int updateUsableAmtOut(List<AcctInfoMain> acctInfoMainList);

	Page<AcctInfoMainBookDto> pageInfoMain(Page page, @Param("info") AcctInfoMainBookDto info);
}
