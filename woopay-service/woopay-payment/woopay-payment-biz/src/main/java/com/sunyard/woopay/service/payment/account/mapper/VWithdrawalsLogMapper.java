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

package com.sunyard.woopay.service.payment.account.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.data.datascope.WoopayBaseMapper;
import com.sunyard.woopay.service.payment.account.entity.VWithdrawalsLog;
import com.sunyard.woopay.service.payment.dto.VWithdrawalsLogDto;
import com.sunyard.woopay.service.payment.dto.VWithdrawalsLogEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 提现流水表
 *
 * @author pigx code generator
 * @date 2021-04-01 16:55:31
 */
@Mapper
public interface VWithdrawalsLogMapper extends WoopayBaseMapper<VWithdrawalsLog> {

    @DS("#last")
    Page<VWithdrawalsLog> pageList(Page page, @Param("info") VWithdrawalsLogDto vWithdrawalsLogDto, String dsName);

    @DS("#last")
    int deleteBywithdrawalId(@Param("withdrawalsId")String withdrawalsId,String dsName);

    @DS("#last")
    List<VWithdrawalsLogEntity> excelList(@Param("info") VWithdrawalsLogDto vWithdrawalsLogDto, String dsName);

}
