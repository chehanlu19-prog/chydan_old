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

package com.sunyard.woopay.service.recon.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.data.dto.req.ReOrderDtlLogReqDto;
import com.sunyard.woopay.data.dto.resp.ReOrderDtlLogRespDto;
import com.sunyard.woopay.data.entity.ReOrderDtlLog;

import java.util.List;

/**
 * 订单对账结果明细表
 *
 * @author pigx code generator
 * @date 2022-03-06 15:04:44
 */
public interface ReOrderDtlLogService extends IService<ReOrderDtlLog> {

    Page<ReOrderDtlLogRespDto> queryReOrderDtlErrLogList(Page page, ReOrderDtlLogReqDto bizContent);

	String sumTotalAmt(String billDate);

	List<ReOrderDtlLog> findReOrderDtlLog(String funderId, String billDate);

	List<ReOrderDtlLog> findMchReOrderDtlLog(String organId, String startBillDate, String endBillDate);

	List<ReOrderDtlLog> findFundReOrderDtlLog(String funderId, String startBillDate, String endBillDate);

	boolean updateIsMonthFlag(ReOrderDtlLog reOrderDtlLogOld);

	List<ReOrderDtlLog> findReOrderDtlLogByMch(String mchId, String billDate);
}
