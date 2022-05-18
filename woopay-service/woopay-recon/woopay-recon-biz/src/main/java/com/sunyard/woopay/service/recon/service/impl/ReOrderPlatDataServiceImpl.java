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

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.ReconBizDealError;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.OrderLogAdjust;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.ReOrderPlatData;
import com.sunyard.woopay.data.mapper.OrderLogAdjustMapper;
import com.sunyard.woopay.data.mapper.ReOrderPlatDataMapper;
import com.sunyard.woopay.data.po.OrderLogRefundPo;
import com.sunyard.woopay.data.po.ReOrderPlatDataPo;
import com.sunyard.woopay.service.recon.service.ReOrderPlatDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.klock.annotation.Klock;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 平台订单数据表
 *
 * @author li.xiang
 * @date 2022-03-03 16:44:37
 */
@Slf4j
@Service
public class ReOrderPlatDataServiceImpl extends ServiceImpl<ReOrderPlatDataMapper, ReOrderPlatData> implements ReOrderPlatDataService {

	private String orderErrorMsg="";

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private ReOrderPlatDataMapper reOrderPlatDataMapper;

	@Autowired
	private OrderLogAdjustMapper orderLogAdjustMapper;

	@Override
	public void removeReOrderPlatData(String billDate) {
		reOrderPlatDataMapper.removeReOrderPlatData(billDate);
	}

	//@Override
	private R insertReOrderPlatDataForOrder(String processId,String billDate) {
		int success = 0;
		int orderNum = reOrderPlatDataMapper.getOrderLogMax(billDate);
		if(orderNum == 0){
			return R.ok();
		}
		log.info("orderNum==="+orderNum);
		int num = 0;
		int forSize = 1;
		if(orderNum>1000){
			forSize = orderNum/1000;
		}
		log.info("forSize==="+forSize);
		for(int i=0;i<forSize;i++){
//			success = reOrderPlatDataMapper.insertReOrderPlatDataForOrder(processId,billDate,num,1000);
			List<ReOrderPlatData> reOrderPlatDataList = new ArrayList<>();
			// 查询支付订单
			List<OrderLogPay> orderLogPayList = reOrderPlatDataMapper.pageQueryPayOrderData(billDate,num,1000);
			for(OrderLogPay orderLogPay : orderLogPayList){
				// 平台订单数据源
				ReOrderPlatData reOrderPlatData = new ReOrderPlatData();
				BeanUtils.copyProperties(orderLogPay, reOrderPlatData);
				reOrderPlatData.setPlatOrderDataId(sequence.nextNo());
				// 查询订单调整流水
				QueryWrapper queryWrapper = new QueryWrapper();
				queryWrapper.eq("order_id", orderLogPay.getOrderId());
				List<OrderLogAdjust> orderLogAdjustList = orderLogAdjustMapper.selectList(queryWrapper);
				if(!orderLogAdjustList.isEmpty()){
					reOrderPlatData.setOrderPayAjustData(JSONUtil.toJsonStr(orderLogAdjustList));
				}
				if(orderLogPay.getBizType().equals("00")){
					// 支付-全额
					reOrderPlatData.setPayType("00");
					reOrderPlatData.setOrderType("01");
				} else if(orderLogPay.getBizType().equals("01")){
					// 支付-分期
					reOrderPlatData.setPayType("01");
					reOrderPlatData.setOrderType("01");
				} else{
					// 还款
					reOrderPlatData.setOrderType("03");
				}

				reOrderPlatData.setTrxPayTime(orderLogPay.getOrderPayTime());
				reOrderPlatData.setTrxPayCreateTime(orderLogPay.getCreatedTime().toString());
				reOrderPlatData.setProcessId(processId);
				reOrderPlatData.setBillDate(billDate);
				reOrderPlatData.setTxnStatus(orderLogPay.getOrderStatus());
				reOrderPlatData.setNextReconFlag("0");
				reOrderPlatData.setOrderPayAmt(orderLogPay.getPayAmt());
				reOrderPlatDataList.add(reOrderPlatData);
			}
			success = reOrderPlatDataMapper.insertBatchSomeColumn(reOrderPlatDataList);
			num += 1000;
		}
		if(success>0){
			return R.ok();
		}else {
			return R.failed("支付订单流水同步失败");
		}
	}

	//@Override
	private R insertReOrderPlatDataForReFund(String processId,String billDate) {
		int success = 0;
		int orderNum = reOrderPlatDataMapper.getRefundMax(DateUtils.toDateYmdStr(billDate));
		if(orderNum == 0){
			return R.ok();
		}
		log.info("orderNum==="+orderNum);
		int num = 0;
		int forSize = 1;
		if(orderNum>1000){
			forSize = orderNum/1000;
		}
		log.info("forSize==="+forSize);
		for(int i=0;i<forSize;i++){
//			success = reOrderPlatDataMapper.insertReOrderPlatDataForReFund(processId,billDate,num,1000);
			List<ReOrderPlatData> reOrderPlatDataList = new ArrayList<>();
			// 查询退款订单
			List<OrderLogRefundPo> orderLogRefundPoList = reOrderPlatDataMapper.pageQueryRefundOrderData(DateUtils.toDateYmdStr(billDate),num,1000);
			for(OrderLogRefundPo orderLogRefund : orderLogRefundPoList){
				// 平台订单数据源
				ReOrderPlatData reOrderPlatData = new ReOrderPlatData();
				BeanUtils.copyProperties(orderLogRefund, reOrderPlatData);
				reOrderPlatData.setPlatOrderDataId(sequence.nextNo());
				// 查询订单调整流水
				QueryWrapper queryWrapper = new QueryWrapper();
				queryWrapper.eq("order_id", orderLogRefund.getRefundOriOrderId());
				List<OrderLogAdjust> orderLogAdjustList = orderLogAdjustMapper.selectList(queryWrapper);
				if(!orderLogAdjustList.isEmpty()){
					reOrderPlatData.setOrderPayAjustData(JSONUtil.toJsonStr(orderLogAdjustList));
				}
				reOrderPlatData.setOrderId(orderLogRefund.getRefundId());
				reOrderPlatData.setPrntOrderId(orderLogRefund.getPrntRefundId());
				reOrderPlatData.setOutOrderId(orderLogRefund.getOutRefundId());
				reOrderPlatData.setOrderPayAmt(orderLogRefund.getOrderShRefundAmt());
				reOrderPlatData.setSubject(orderLogRefund.getReason());
				reOrderPlatData.setOrderType("02");
				reOrderPlatData.setTrxPayTime(orderLogRefund.getRefundTime());
				reOrderPlatData.setTrxPayCreateTime(orderLogRefund.getCreatedTime().toString());
				reOrderPlatData.setProcessId(processId);
				reOrderPlatData.setBillDate(billDate);
				if(StringUtils.isEmpty(orderLogRefund.getRefundTime()) || !StringUtils.equals(orderLogRefund.getRefundTime().substring(0,8), billDate)){
					// 退款完成时间为空，或者跟账单日期（退款创建时间）不是同一天，说明"退款中"
					reOrderPlatData.setTxnStatus("2");
				} else {
					reOrderPlatData.setTxnStatus(orderLogRefund.getRefundStatus());
				}
				reOrderPlatData.setNextReconFlag("0");
				reOrderPlatData.setFunderPayStatus(orderLogRefund.getFunderPayStatus());
				reOrderPlatData.setOperatorId(orderLogRefund.getOperatorId());
				reOrderPlatData.setOperatorName(orderLogRefund.getOperatorName());
				reOrderPlatData.setSource(orderLogRefund.getSource());
				if(orderLogRefund.getBizType().equals("00")){
					// 支付-全额
					reOrderPlatData.setPayType("00");
				} else if(orderLogRefund.getBizType().equals("01")){
					// 支付-分期
					reOrderPlatData.setPayType("01");
				}
				reOrderPlatDataList.add(reOrderPlatData);
			}
			success = reOrderPlatDataMapper.insertBatchSomeColumn(reOrderPlatDataList);
			num += 1000;
		}
		if(success>0){
			return R.ok();
		}else {
			return R.failed("退款订单流水同步失败");
		}
	}

	@Override
	@Klock(keys = {"#billDate"})
	public R insertReOrderPlatDate(String processId, String billDate) throws Exception{
		try {
			R r = insertReOrderPlatDataForOrder(processId, billDate);
			R r1 = insertReOrderPlatDataForReFund(processId, billDate);

			if (r.getCode() == 0 && r1.getCode() == 0) {
				return R.ok();
			} else {
				if (r.getMsg() != null) {
					orderErrorMsg = orderErrorMsg + "," + r.getMsg();
				}
				if (r1.getMsg() != null) {
					orderErrorMsg = orderErrorMsg + "," + r1.getMsg();
				}
				orderErrorMsg = orderErrorMsg.substring(1, orderErrorMsg.length());
				return R.failed(orderErrorMsg);
			}
		} catch (Exception e){
			log.error("通道数据同步失败，业务处理失败：", e);
			throw new BusinessProcessFailException(ReconBizDealError.RE_ORDER_DATA_FAILD);
		}
	}

	@Override
	public int count(String processId, String billDate, String nextReconFlag) {
		return baseMapper.countPlatData(processId, billDate, nextReconFlag);
	}

	@Override
	public List<ReOrderPlatDataPo> page(int size, int index, String processId, String billDate, String nextReconFlag) {
		return baseMapper.pageQueryPlatData(size, index, processId, billDate, nextReconFlag);
	}
}
