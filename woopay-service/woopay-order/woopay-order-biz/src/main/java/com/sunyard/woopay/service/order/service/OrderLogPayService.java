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
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.RepayPlan;
import com.sunyard.woopay.service.order.dto.req.OrderReconQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.QueryOrderLogPayReqDto;
import com.sunyard.woopay.service.order.dto.resp.QueryOrderLogPayRespDto;

import java.util.List;

/**
 * 支付订单流水表
 *
 * @author pigx code generator
 * @date 2021-11-19 17:12:56
 */
public interface OrderLogPayService extends IService<OrderLogPay> {

	boolean saveInfo(OrderLogPay orderLogPay);

	OrderLogPay queryByOrderId(String orderId,String outOrderId);

	List<RepayPlan> queryRepayInfo(List orderIdList);

	List<OrderLogPay> pageQuery(String customerId,String merchantId ,String orderStatus, int pageNo, int pageSize);

	List<OrderLogPay> queryByOrderStatus(String orderStatus,String funderPayStatus,String splitStatus,String chargeOffStatus);

	List<OrderLogPay> queryRepayByOrderStatus(String orderStatus,String chargeOffStatus);

	boolean updateOrderStatus(String orderId, String orderStatus,String msg);

	boolean updateChargeOffStatus(String orderId, String chargeOffStatus);

	boolean updateSplitStatus(String orderId, String splitStatus);

	boolean updateFunderPayStatus(OrderLogPay orderLogPay, String funderPayStatus);

	QueryOrderLogPayRespDto queryOrderLogPayPage(Page page , QueryOrderLogPayReqDto queryOrderLogPayReqDto);

	R queryOrderLogPayPageM(Page page , QueryOrderLogPayReqDto queryOrderLogPayReqDto);

	List<OrderLogPay> pageQueryRecon(OrderReconQueryReqDto orderReconQueryReqDto);

	List<OrderLogPay> queryByQuotaStatus(String orderStatus, String quotaUpdateStatus,long queryNum);

	OrderLogPay payOrderQueryByPlanId(String repayPlanId);

	boolean saveRepayInfo(OrderLogPay orderLogPay);

	OrderLogPay queryByOrderIdSourceId(String orderId,String outOrderId,String sourceId);

	List<OrderLogPay> querySubList(String prntOrderId);

	void updateRepaymentPlanUpdateFlag(List<OrderLogPay> repaymentPlanUpdateOrders, String flag,String repaynotifyStatus);

	List<OrderLogPay> selectOrdersByReserve1(String reserve1);

	List<OrderLogPay> custFirstPay(String customerId,String merchantId, String orderStatus,String bizType,String nowDate,String orderId);

	Integer custFirstRepay(String merchantId,String nowDate);

	List<OrderLogPay> storeFirstPay(String merchantId, String storeId, String orderStatus, String bizType, String nowDate);

	List<OrderLogPay> todayOvdOrder();

	List<OrderLogPay> firstRepayOrder(String orderId,String nowDate);

	List<OrderLogPay> ovdRepayOrderNum(String nowDate,String orderId);

	R updateDepositStatusById(String orderId);

	Rresult queryPendFund(OrderLogPay orderLogPay);

}
