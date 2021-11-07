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
package com.sunyard.woopay.service.order.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.dto.OrderRefundReqDto;
import com.sunyard.woopay.exchange.dto.OrderRefundRespDto;
import com.sunyard.woopay.exchange.feign.WoopayCoreFeign;
import com.sunyard.woopay.service.order.mapper.RefOrdLogMapper;
import com.sunyard.woopay.service.order.po.RefOrdLog;
import com.sunyard.woopay.service.order.service.RefOrdLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 订单退款主表流水
 *
 * @author pigx code generator
 * @date 2021-03-09 14:32:26
 */
@Service
public class RefOrdLogServiceImpl extends ServiceImpl<RefOrdLogMapper, RefOrdLog> implements RefOrdLogService {

	@Autowired
	private WoopayCoreFeign woopayCoreFeign;

	@Override
	public List<RefOrdLog> selectRefOrdLogs(String bizSysId, String bizUsrId,String mchOrdId, String orgPayOrdId,String status) {
		QueryWrapper<RefOrdLog> queryWrapper = new QueryWrapper();
		queryWrapper.eq("biz_sys_id",bizSysId);
		queryWrapper.eq("biz_usr_id",bizUsrId);
		if(null!=orgPayOrdId && orgPayOrdId!=""){
			queryWrapper.eq("org_pay_ord_id",orgPayOrdId);
		}else{
			queryWrapper.eq("org_req_ord_id",mchOrdId);
		}
		if(null!=status && status!=""){
			queryWrapper.and(wr->{
				String[] deviceIds = StringUtils.split(status, ",");
				Arrays.stream(deviceIds).forEach(e->{
					wr.eq("txn_status", e).or();
				});
			});
		}
		return baseMapper.selectList(queryWrapper);
	}

	@Override
	public RefOrdLog selectRefOrdLog(String bizSysId, String sellerId, String reqRefOrdId, String refOrdId) {
		QueryWrapper<RefOrdLog> queryWrapper = new QueryWrapper();
		if(StringUtils.isNotEmpty(reqRefOrdId)){
			queryWrapper.eq("biz_sys_id",bizSysId);
			queryWrapper.eq("biz_usr_id",sellerId);
			queryWrapper.eq("req_ref_ord_id",reqRefOrdId);
		}else{
			queryWrapper.eq("ref_ord_id",refOrdId);
		}
		return baseMapper.selectOne(queryWrapper);
	}

	@Override
	public ApiRespDto<OrderRefundRespDto> orderRefundOrd(ApiReqDto<OrderRefundReqDto> apiReqDto) {
		return woopayCoreFeign.orderRefundOrd(apiReqDto);
	}

	@Override
	public RefOrdLog selectRefundLogByReqRef(String bizSysId, String reqRefOrdId, String bizUsrId) {
		QueryWrapper<RefOrdLog> queryWrapper = new QueryWrapper();
		queryWrapper.eq("biz_sys_id",bizSysId);
		queryWrapper.eq("biz_usr_id",bizUsrId);
		queryWrapper.eq("req_ref_ord_id",reqRefOrdId);
		return baseMapper.selectOne(queryWrapper);
	}

	@Override
	public RefOrdLog selectRefOrdLogByRefOrdId(String refOrdId) {
		QueryWrapper<RefOrdLog> queryWrapper = new QueryWrapper();
		queryWrapper.eq("ref_ord_id",refOrdId);
		return baseMapper.selectOne(queryWrapper);
	}

	@Override
	public boolean insert(RefOrdLog refOrdLog) {
		return baseMapper.insert(refOrdLog) == 1;
	}

	@Override
	public List<RefOrdLog> queryRefOrdersByStatus(String txnStatus, String acctStatus) {
		QueryWrapper<RefOrdLog> queryWrapper = new QueryWrapper();
		queryWrapper.eq("txn_status",txnStatus);
		queryWrapper.eq("acct_status",acctStatus);
		return baseMapper.selectList(queryWrapper);
	}

	@Override
	public List<RefOrdLog> queryRefOrdersByAcctStatus(String acctStatus) {
		QueryWrapper<RefOrdLog> queryWrapper = new QueryWrapper();
		queryWrapper.eq("acct_status",acctStatus);
		return baseMapper.selectList(queryWrapper);
	}

	@Override
	public int countRefundOrder(String bizSysId, String merchantId, String txnDate) {
		return baseMapper.countRefundOrder(bizSysId, merchantId, txnDate);
	}

	@Override
	public List<RefOrdLog> pageQueryRefundOrder(int pageSize, int startIndex, String bizSysId, String merchantId, String txnDate) {
		return baseMapper.pageQueryRefundOrder(pageSize, startIndex, bizSysId, merchantId, txnDate);
	}
}
