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
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.data.po.QueryRefundReqDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 退款订单流水表
 *
 * @author pigx code generator
 * @date 2021-11-19 17:12:53
 */
@Mapper
public interface OrderLogRefundMapper extends WoopayBaseMapper<OrderLogRefund> {

	OrderLogRefund getSyncStatus(String orderId);

	//前端查询主订单
	Page<OrderLogRefund> queryPage(@Param("page") Page page, @Param("query") QueryRefundReqDto queryRefundReqDto);

	String getSumRefRepayAmt(@Param("prntRefundId") String prntRefundId ,@Param("refundType") String refundType);

	List<OrderLogRefund> getWaitRefundSplitOrder(@Param("startDate") String startTime , @Param("endDate") String endTime);
}
