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

package com.sunyard.woopay.service.order.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.service.order.dto.req.OrderReconQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.QueryOrderLogRefundReqDto;
import com.sunyard.woopay.service.order.dto.resp.QueryOrderLogRefundRespDto;

import java.util.List;

/**
 * 退款订单流水表
 *
 * @author pigx code generator
 * @date 2021-11-19 17:12:53
 */
public interface OrderLogRefundService extends IService<OrderLogRefund> {

	boolean saveInfo(OrderLogRefund orderLogRefund);

	OrderLogRefund queryByOutOrderId(String outOrderId);

	boolean updateRefundStatus(String refundId,String refundStatus,String splitStatus,String chargeOffStatus,String notifyCreditStatus);

	QueryOrderLogRefundRespDto queryOrderLogRefundPage(Page page , QueryOrderLogRefundReqDto queryOrderLogRefundReqDto);

	R queryOrderLogRefundPageM(Page page , QueryOrderLogRefundReqDto queryOrderLogRefundReqDto);

	List<OrderLogRefund> pageQueryRecon(OrderReconQueryReqDto pageQueryRecon);

	List<OrderLogRefund> queryByOrderStatus(String refundStatus, String splitStatus, String chargeOffStatus,String refundType);


}
