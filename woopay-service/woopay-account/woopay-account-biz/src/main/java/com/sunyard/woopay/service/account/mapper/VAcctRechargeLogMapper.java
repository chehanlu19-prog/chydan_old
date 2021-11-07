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

package com.sunyard.woopay.service.account.mapper;

import com.sunyard.woopay.common.data.datascope.WoopayBaseMapper;
import com.sunyard.woopay.service.account.dto.BoaAcctRechargeDto;
import com.sunyard.woopay.service.account.entity.VAcctRechargeLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 虚拟账务充值流水表
 *
 * @author daoq.c
 * @date 2021-03-29 20:41:05
 */
@Mapper
public interface VAcctRechargeLogMapper extends WoopayBaseMapper<VAcctRechargeLog> {

    /**
     * 分页查询
     * @param pageSize
     * @param startIndex
     * @param boaDate
     * @param bizSysId
     * @return
     */
    List<BoaAcctRechargeDto> pageQueryBoaAcctRecharge(@Param("pageSize") int pageSize,
                                                      @Param("startIndex") int startIndex,
                                                      @Param("boaDate") String boaDate,
                                                      @Param("bizSysId") String bizSysId);

    List<VAcctRechargeLog> findAll(@Param("arrivalFlag") String arrivalFlag);

    List<VAcctRechargeLog> findNotAllocationAll(@Param("arrivalFlag") String arrivalFlag);

    /**
     * 查询当前系统日前之前，资金未到账的记账流水
     * @param arrivalDate
     * @return
     */
    List<VAcctRechargeLog> findNotArrival(@Param("arrivalDate") String arrivalDate);


    void updateRefundResult(VAcctRechargeLog vAcctRechargeLog);
}
