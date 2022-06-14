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

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.RepayPlan;
import com.sunyard.woopay.data.mapper.OrderLogPayMapper;
import com.sunyard.woopay.service.order.dto.req.OrderReconQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.QueryOrderLogRePayReqDto;
import com.sunyard.woopay.service.order.dto.resp.QueryOrderLogRePayRespDto;
import com.sunyard.woopay.service.order.dto.resp.RePayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.service.OrderLogRePayService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 支付订单流水表
 *
 * @author pigx code generator
 * @date 2021-11-19 17:12:56
 */
@Service
@Slf4j
public class OrderLogRePayServiceImpl extends ServiceImpl<OrderLogPayMapper, OrderLogPay> implements OrderLogRePayService {

    @Override
	public boolean saveInfo(OrderLogPay orderLogPay) {
		LocalDateTime currentTime = LocalDateTime.now();
		orderLogPay.setSplitStatus(SplitStatusEnum.WAIT_SPLIT.getCode());//待分账
		orderLogPay.setFunderPayStatus(FunderPayStatusEnum.WAIT_FUNDER_PAY.getCode());//待垫资
		orderLogPay.setRepayStatus(RepayStatusEnum.NO_REPAY.getCode());//0-不涉及 1-待还款 2-已完成 3-部分还款 4-已逾期
		orderLogPay.setOrderStatus(OrderStatusEnum.WAIT_PAY.getCode());//已下单
		orderLogPay.setChargeOffStatus(ChargeOffStatusEnum.WAIT_ACCT.getCode());//落账处理状态
		orderLogPay.setOrderSumAjustAmt(BigDecimal.ZERO);
		orderLogPay.setOrderPayAjustAmt(BigDecimal.ZERO);
		orderLogPay.setDeletedFlag(DeletedFlagEnum.DEFAULT.getCode());//未删除标记
		orderLogPay.setUpdatedTime(currentTime);
		orderLogPay.setCreatedTime(currentTime);
		return super.save(orderLogPay);
	}

	@Override
	public OrderLogPay queryByOrderId(String orderId, String outOrderId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		if(StringUtils.isNotEmpty(orderId)){
			queryWrapper.eq("order_id",orderId);
		}
		if(StringUtils.isNotEmpty(outOrderId)){
			queryWrapper.eq("out_order_id",outOrderId);
		}
		return baseMapper.selectOne(queryWrapper);
	}

	@Override
	public List<RepayPlan> queryRepayInfo(List orderIdList) {
		return baseMapper.queryRepayInfo(orderIdList);
	}

	@Override
	public List<OrderLogPay> pageQuery(String customerId,String merchantId, String orderStatus, int pageNo, int pageSize) {
		QueryWrapper queryWrapper=new QueryWrapper();
		queryWrapper.eq("customer_id",customerId);
		if(StringUtils.isNotEmpty(merchantId)){
			queryWrapper.eq("merchant_id",merchantId);
		}
		if(StringUtils.isNotEmpty(orderStatus)){
			if(QueryTypeEnum.WAIT_REPAY.getCode().equals(orderStatus)){//待还款
				queryWrapper.eq("order_status",OrderStatusEnum.PAY_SUCCESS.getCode());//订单状态:已完成
				queryWrapper.eq("repay_status", RepayStatusEnum.WAIT_REPAY.getCode());//还款状态：待还款
				queryWrapper.eq("biz_type", BizTypeEnum.STAGE.getCode());//分期支付
			}else if(QueryTypeEnum.REPAY_SUCCESS.getCode().equals(orderStatus)){//已完成
				queryWrapper.eq("order_status",OrderStatusEnum.PAY_SUCCESS.getCode());//订单状态:已完成
				queryWrapper.in("repay_status", RepayStatusEnum.NO_REPAY.getCode(),RepayStatusEnum.REPAY_SUCCESS.getCode());//还款状态：已完成
			}else if(QueryTypeEnum.OVERDUE.getCode().equals(orderStatus)){//已逾期
				queryWrapper.eq("order_status",OrderStatusEnum.PAY_SUCCESS.getCode());//订单状态:已完成
				queryWrapper.eq("repay_status",RepayStatusEnum.OVERDUE.getCode());//还款状态：已逾期
				queryWrapper.eq("biz_type",BizTypeEnum.STAGE.getCode());//分期支付
			}else{//待支付
				queryWrapper.eq("order_status",orderStatus);
			}
		}
		queryWrapper.notIn("biz_type",BizTypeEnum.REPAY.getCode());//去掉还款的订单
		queryWrapper.orderByDesc("created_time");
		if(pageNo==0 && pageSize==0){
			pageSize = 100;
		}
		IPage<OrderLogPay> orderInfo =super.page(new Page(pageNo,pageSize), queryWrapper);
		return orderInfo.getRecords();
	}

	@Override
	public List<OrderLogPay> queryByOrderStatus(String orderStatus,String funderPayStatus,String splitStatus,String chargeOffStatus) {
		QueryWrapper queryWrapper = new QueryWrapper();
		if(StringUtils.isNotEmpty(orderStatus)){
			queryWrapper.eq("order_status",orderStatus);
		}
		if(StringUtils.isNotEmpty(funderPayStatus)){
			queryWrapper.eq("funder_pay_status",funderPayStatus);
			queryWrapper.eq("biz_type",BizTypeEnum.STAGE.getCode());
		}
		if(StringUtils.isNotEmpty(splitStatus)){
			queryWrapper.eq("split_status",splitStatus);
		}
		if(StringUtils.isNotEmpty(chargeOffStatus)){
			queryWrapper.eq("charge_off_status",chargeOffStatus);
		}
		queryWrapper.le("DATE_FORMAT(CREATED_TIME,'%Y%m%d')",LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		queryWrapper.ge("DATE_FORMAT(CREATED_TIME,'%Y%m%d')",LocalDateTime.now().minus( 5, ChronoUnit.DAYS ).format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		return super.list(queryWrapper);
	}

	/**
	 * 更新支付订单状态
	 * @return
	 */
	@Override
	public boolean updateOrderStatus(String orderId, String orderStatus,String msg) {
		OrderLogPay ordPay = new OrderLogPay();
		ordPay.setOrderId(orderId);
		if(StringUtils.isNotEmpty(orderStatus)){
			ordPay.setOrderStatus(orderStatus);
		}
		if(StringUtils.isNotEmpty(msg)){
			ordPay.setOrderStatusDesc(msg);
		}
		ordPay.setUpdatedTime(LocalDateTime.now());
		return super.updateById(ordPay);
	}


	/**
	 * 前端查询还款订单流水表(平台查询)
	 * @return
	 */
	@Override
	public QueryOrderLogRePayRespDto queryOrderLogRePayPage(Page page, QueryOrderLogRePayReqDto queryOrderLogRePayReqDto) {
		QueryWrapper queryWrapper = new QueryWrapper();
		if(StringUtils.isNotEmpty(queryOrderLogRePayReqDto.getOrderId())){
			queryWrapper.like("order_id",queryOrderLogRePayReqDto.getOrderId());
		}
		if(StringUtils.isNotEmpty(queryOrderLogRePayReqDto.getOutOrderId())){
			queryWrapper.like("out_order_id",queryOrderLogRePayReqDto.getOutOrderId());
		}
		if(queryOrderLogRePayReqDto.getRequestTime()!=null && queryOrderLogRePayReqDto.getRequestTime().size()==2){
			if(StringUtils.isNotEmpty(queryOrderLogRePayReqDto.getRequestTime().get(0)) && queryOrderLogRePayReqDto.getRequestTime().get(0).length()>=10) {
				String afterDate = queryOrderLogRePayReqDto.getRequestTime().get(0).substring(0,10);
				queryWrapper.ge("DATE_FORMAT(REQUEST_TIME,'%Y-%m-%d')",afterDate);
			}
			if(StringUtils.isNotEmpty(queryOrderLogRePayReqDto.getRequestTime().get(1)) && queryOrderLogRePayReqDto.getRequestTime().get(1).length()>=10) {
				String beforeDate = queryOrderLogRePayReqDto.getRequestTime().get(1).substring(0,10);
				queryWrapper.le("DATE_FORMAT(REQUEST_TIME,'%Y-%m-%d')",beforeDate);
			}
		}
		if(StringUtils.isNotEmpty(queryOrderLogRePayReqDto.getCustomerId())){
			queryWrapper.like("customer_id",queryOrderLogRePayReqDto.getCustomerId());
		}
		if(StringUtils.isNotEmpty(queryOrderLogRePayReqDto.getCustomerName())){
			queryWrapper.like("customer_name",queryOrderLogRePayReqDto.getCustomerName());
		}
		if(StringUtils.isNotEmpty(queryOrderLogRePayReqDto.getMerchantId())){
			queryWrapper.like("merchant_id",queryOrderLogRePayReqDto.getMerchantId());
		}
		if(StringUtils.isNotEmpty(queryOrderLogRePayReqDto.getMerchantName())){
			queryWrapper.like("merchant_name",queryOrderLogRePayReqDto.getMerchantName());
		}
		if(StringUtils.isNotEmpty(queryOrderLogRePayReqDto.getOrderStatus())){
			queryWrapper.eq("order_status",queryOrderLogRePayReqDto.getOrderStatus());
		}
		if(StringUtils.isNotEmpty(queryOrderLogRePayReqDto.getRepayPlanId())){
			queryWrapper.eq("repay_plan_id",queryOrderLogRePayReqDto.getRepayPlanId());
		}
		queryWrapper.eq("biz_type",BizTypeEnum.REPAY.getCode());
		queryWrapper.eq("biz_scenes","04");
		queryWrapper.orderByDesc("order_id");
		IPage<OrderLogPay> orderInfo = super.page(page, queryWrapper);
		List<OrderLogPay> list = orderInfo.getRecords();
		QueryOrderLogRePayRespDto queryOrderLogRePayRespDto = new QueryOrderLogRePayRespDto();
		queryOrderLogRePayRespDto.setList(list);
		queryOrderLogRePayRespDto.setNum(orderInfo.getTotal());
		return queryOrderLogRePayRespDto;
	}


	/**
	 * 前端查询支付订单流水表(商户查询)
	 * @return
	 */
	@Override
	public R queryOrderLogRePayPageM(Page page, QueryOrderLogRePayReqDto queryOrderLogRePayReqDto) {
		//获取当前登录用户信息
		WoopayUser woopayUser = SecurityUtils.getUser();
		if(woopayUser == null || woopayUser.getOrganId() == null || woopayUser.getOrganType() == null){
			//登录用户信息未获取到，返回访问权限不足
			return R.failed("访问权限不足");
		}
		String organId = woopayUser.getOrganId();
		String organType = woopayUser.getOrganType();
		//商户查询时,只查询商户编号为当前机构编号的数据
		if(!organType.equals("M")){
			//登录的用户不属于商户类型
			return R.failed("访问权限不足");
		}
		queryOrderLogRePayReqDto.setMerchantId(organId);
		//进行查询
		return R.ok(queryOrderLogRePayPage(page, queryOrderLogRePayReqDto));
	}

	@Override
	public List<OrderLogPay> pageQueryRecon(OrderReconQueryReqDto orderReconQueryReqDto) {
		QueryWrapper queryWrapper=new QueryWrapper();
		queryWrapper.eq("merchant_id", orderReconQueryReqDto.getMerchantId());
		queryWrapper.eq("gallery_id", orderReconQueryReqDto.getGalleryId());
		queryWrapper.eq("recon_date", orderReconQueryReqDto.getReconDate());
//		queryWrapper.eq("recon_status","1"); // 对账成功
		queryWrapper.in("order_status", OrderStatusEnum.PAY_SUCCESS.getCode(), OrderStatusEnum.REFUND_SUCCESS.getCode());
		IPage<OrderLogPay> orderInfo =super.page(new Page(orderReconQueryReqDto.getPageNo(), orderReconQueryReqDto.getPageSize()), queryWrapper);
		return orderInfo.getRecords();
	}

	@Override
	public List<OrderLogPay> queryByQuotaStatus(String orderStatus, String quotaUpdateStatus) {
		QueryWrapper queryWrapper = new QueryWrapper();
		if(StringUtils.isNotEmpty(orderStatus)){
			queryWrapper.eq("order_status",orderStatus);
		}
		if(StringUtils.isNotEmpty(quotaUpdateStatus)){
			queryWrapper.eq("QUOTA_UPDATE_STATUS",quotaUpdateStatus);
		}
		queryWrapper.lt("DATE_FORMAT(CREATED_TIME,'%Y%m%d')",LocalDateTime.now().plusDays(-2).format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		return super.list(queryWrapper);
	}

	@Override
	public R<List<OrderLogPay>> queryRepayList(String orderId) {
		//PRNT_ORDER_ID 通过此id查询主单关联的子单信息
		QueryWrapper queryWrapper=new QueryWrapper();
		queryWrapper.eq("PRNT_ORDER_ID", orderId);
//		return  baseMapper.selectList(queryWrapper);
		try {
			log.info("还款订单信息查询入参:{}", JSONUtil.toJsonStr(orderId));
			if (StringUtils.isEmpty(orderId)) {
				return R.failed("平台编号不能为空！");
			}

			List<OrderLogPay> orderLogPayList = baseMapper.selectList(queryWrapper);
			if (orderLogPayList == null) {
				return R.failed("未查询到订单信息！");
			}
			return R.ok(orderLogPayList);
		} catch (Exception e) {
			log.error("查询订单信息，发送请求失败！！！", e);
			return R.failed(RespCode.FAIL.value());
		}
	}

	@Override
	public boolean updateChargeOffStatus(String orderId, String chargeOffStatus) {
		OrderLogPay ordPay = new OrderLogPay();
		ordPay.setOrderId(orderId);
		ordPay.setChargeOffStatus(chargeOffStatus);
		ordPay.setUpdatedTime(LocalDateTime.now());
		return super.updateById(ordPay);
	}

	@Override
	public boolean updateSplitStatus(String orderId, String splitStatus) {
		OrderLogPay ordPay = new OrderLogPay();
		ordPay.setOrderId(orderId);
		ordPay.setSplitStatus(splitStatus);
		ordPay.setUpdatedTime(LocalDateTime.now());
		return super.updateById(ordPay);
	}

	@Override
	public boolean updateFunderPayStatus(OrderLogPay orderLogPay, String funderPayStatus) {
		OrderLogPay ordPay = new OrderLogPay();
		ordPay.setOrderId(orderLogPay.getOrderId());
		ordPay.setFunderPayStatus(funderPayStatus);
		if(StringUtils.isNotEmpty(orderLogPay.getRespCode())){
			ordPay.setRespCode(orderLogPay.getRespCode());
		}
		if(StringUtils.isNotEmpty(orderLogPay.getRespMsg())){
			ordPay.setRespMsg(orderLogPay.getRespMsg());
		}
		ordPay.setUpdatedTime(LocalDateTime.now());
		return super.updateById(ordPay);
	}
}
