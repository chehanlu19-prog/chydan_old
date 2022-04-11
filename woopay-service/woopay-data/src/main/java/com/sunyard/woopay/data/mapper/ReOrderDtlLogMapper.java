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
import com.sunyard.woopay.data.dto.req.ReOrderDtlLogReqDto;
import com.sunyard.woopay.data.dto.resp.ReOrderDtlLogRespDto;
import com.sunyard.woopay.data.entity.ReOrderDtlLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单对账结果明细表
 *
 * @author pigx code generator
 * @date 2022-03-06 15:04:44
 */
@Mapper
public interface ReOrderDtlLogMapper extends WoopayBaseMapper<ReOrderDtlLog> {

	List<ReOrderDtlLog> getStoreId(@Param("billDate") String billDate, @Param("merchantId") String merchantId);

	String funderPayAmtCollection(@Param("billDate") String billDate, @Param("funderId") String funderId);

	String funderOrderSumAmtCollection(@Param("billDate") String billDate, @Param("funderId") String funderId);

	String funderPayAmtCollection1(@Param("billDate") String billDate, @Param("funderId") String funderId);

	String funderOrderSumAmtCollection1(@Param("billDate") String billDate, @Param("funderId") String funderId);

	String getMchFunderOrderSumAmt(String prntOrderId);

	Page<ReOrderDtlLogRespDto> queryReOrderDtlErrLogList(Page page, @Param("bizContent") ReOrderDtlLogReqDto bizContent);

	String sumTotalAmt(@Param("billDate")String billDate);

	List<ReOrderDtlLog> findReOrderDtlLog(@Param("funderId") String funderId, @Param("billDate") String billDate);

	List<ReOrderDtlLog> getStoreIdDtls(@Param("startBillDate") String startBillDate, @Param("endBillDate") String endBillDate, @Param("merchantId") String merchantId);
}
