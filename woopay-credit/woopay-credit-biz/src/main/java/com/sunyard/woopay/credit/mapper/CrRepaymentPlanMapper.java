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

package com.sunyard.woopay.credit.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.data.datascope.WoopayBaseMapper;
import com.sunyard.woopay.credit.dto.CollectionPo;
import com.sunyard.woopay.credit.dto.req.CrRepaymentPlanReqDto;
import com.sunyard.woopay.credit.dto.req.OverdueDetailQueryReqDto;
import com.sunyard.woopay.credit.dto.resp.CrRepaymentPlanResDto;
import com.sunyard.woopay.credit.dto.resp.OverdueDetailQueryRespDto;
import com.sunyard.woopay.credit.entity.CrRepaymentPlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 还款计划表
 *
 * @author pigx code generator
 * @date 2021-11-19 16:52:21
 */
@Mapper
public interface CrRepaymentPlanMapper extends WoopayBaseMapper<CrRepaymentPlan> {

    Page<CrRepaymentPlanResDto> queryPage(@Param("page") Page page, @Param("query") CrRepaymentPlanReqDto crRepaymentPlanReqDto);

    Integer todayOnOvdOrder(@Param("merchantId") String merchantId);
	String todayOvdOrder(@Param("funderId") String funderId, @Param("nowDate") String nowDate,@Param("merchantId") String merchantId);

	String todayOvdCust(@Param("funderId") String funderId, @Param("nowDate") String nowDate,@Param("merchantId") String merchantId);

	String todayOvdAmt(@Param("funderId") String funderId, @Param("nowDate") String nowDate,@Param("merchantId") String merchantId);
	String todayBuyBackAmt(@Param("funderId") String funderId, @Param("nowDate") String nowDate,@Param("merchantId") String merchantId);


	CollectionPo cusumOvdOrder(@Param("merchantId") String merchantId);

	List<CollectionPo> ovd6days(@Param("merchantId") String merchantId);

	Page<OverdueDetailQueryRespDto> overdueDetail(@Param("page") Page page, @Param("query") OverdueDetailQueryReqDto overdueDetailQueryReqDto);

	String onLoanAmt(@Param("funderId") String funderId,@Param("merchantId") String merchantId);
	String cusumBuybackAmt(@Param("funderId") String funderId,@Param("merchantId") String merchantId);

	List<CrRepaymentPlan> clear(@Param("customerId") String customerId,@Param("nowDate") String nowDate,@Param("merchantId") String merchantId);

	List<CrRepaymentPlan> prePayCust(@Param("customerId") String customerId,@Param("nowDate") String nowDate,@Param("merchantId") String merchantId);
}
