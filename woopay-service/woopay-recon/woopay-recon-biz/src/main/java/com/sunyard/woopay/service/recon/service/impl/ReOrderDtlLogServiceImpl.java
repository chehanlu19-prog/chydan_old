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
package com.sunyard.woopay.service.recon.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.data.dto.req.ReOrderDtlLogReqDto;
import com.sunyard.woopay.data.dto.resp.ReOrderDtlLogRespDto;
import com.sunyard.woopay.data.entity.ReOrderDtlLog;
import com.sunyard.woopay.data.mapper.ReOrderDtlLogMapper;
import com.sunyard.woopay.service.recon.service.ReOrderDtlLogService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 订单对账结果明细表
 *
 * @author pigx code generator
 * @date 2022-03-06 15:04:44
 */
@Service
public class ReOrderDtlLogServiceImpl extends ServiceImpl<ReOrderDtlLogMapper, ReOrderDtlLog> implements ReOrderDtlLogService {

    @Override
    public Page<ReOrderDtlLogRespDto> queryReOrderDtlErrLogList(Page page, ReOrderDtlLogReqDto bizContent) {
        return baseMapper.queryReOrderDtlErrLogList(page, bizContent);
    }

	@Override
	public String sumTotalAmt(String billDate) {
		return baseMapper.sumTotalAmt(billDate);
	}

    @Override
    public List<ReOrderDtlLog> findReOrderDtlLog(String funderId, String billDate) {
        return baseMapper.findReOrderDtlLog(funderId, billDate);
    }

    @Override
    public List<ReOrderDtlLog> findMchReOrderDtlLog(String organId, String startBillDate, String endBillDate) {
        return baseMapper.findMchReOrderDtlLog(organId,startBillDate,endBillDate);
    }

    @Override
    public List<ReOrderDtlLog> findFundReOrderDtlLog(String funderId, String startBillDate, String endBillDate) {
        return baseMapper.findFundReOrderDtlLog(funderId, startBillDate, endBillDate);
    }

    @Override
    public boolean updateIsMonthFlag(ReOrderDtlLog reOrderDtlLogOld) {
        return baseMapper.updateMothFlag(reOrderDtlLogOld);
    }

    @Override
    public List<ReOrderDtlLog> findReOrderDtlLogByMch(String mchId, String billDate) {
        return baseMapper.findReOrderDtlLogByMch(mchId, billDate);
    }
}
