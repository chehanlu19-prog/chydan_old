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
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.data.mapper.OrderLogRefundMapper;
import com.sunyard.woopay.data.po.QueryRefundReqDto;
import com.sunyard.woopay.service.order.dto.req.OrderReconQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.QueryOrderLogRefundReqDto;
import com.sunyard.woopay.service.order.dto.resp.QueryOrderLogRefundRespDto;
import com.sunyard.woopay.service.order.service.OrderLogRefundService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 退款订单流水表
 *
 * @author pigx code generator
 * @date 2021-11-19 17:12:53
 */
@Service
public class OrderLogRefundServiceImpl extends ServiceImpl<OrderLogRefundMapper, OrderLogRefund> implements OrderLogRefundService {

	@Override
	public boolean saveInfo(OrderLogRefund orderLogRefund) {
		LocalDateTime currentTime = LocalDateTime.now();
		orderLogRefund.setRefundStatus(RefundStatusEnum.WAIT_REFUND.getCode());//1 未退款
		orderLogRefund.setRefundStatusDesc(RefundStatusEnum.WAIT_REFUND.getMsg());
		orderLogRefund.setChargeOffStatus(ChargeOffStatusEnum.WAIT_ACCT.getCode());//1 未落账、2 落账中、3 已落账
		orderLogRefund.setReqTime(LocalDateTime.now());
		orderLogRefund.setSplitStatus(SplitStatusEnum.WAIT_SPLIT.getCode());
		orderLogRefund.setNotifyCreditStatus(NotifyCreditStatusEnum.WAIT_NOTIFY.getCode());
		orderLogRefund.setDeletedFlag(DeletedFlagEnum.DEFAULT.getCode());//未删除标记
		orderLogRefund.setUpdatedTime(currentTime);
		orderLogRefund.setCreatedTime(currentTime);
		orderLogRefund.setRefundApplyStatus(RefundApplyStatusEnum.NO_APPLY.getCode());
		return super.save(orderLogRefund);
	}

	/**
	 * 创建订单退款流水表
	 * @return
	 */
	@Override
	public OrderLogRefund queryByOutOrderId(String outOrderId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("OUT_ORDER_ID",outOrderId);
		return baseMapper.selectOne(queryWrapper);
	}

	/**
	 * 更新退款订单状态
	 * @return
	 */
	@Override
	public boolean updateRefundStatus(String refundId,String refundStatus,String splitStatus,String chargeOffStatus,String notifyCreditStatus) {
		OrderLogRefund ordRefund = new OrderLogRefund();
		ordRefund.setRefundId(refundId);
		if(StringUtils.isNotEmpty(refundStatus)){
			ordRefund.setRefundStatus(refundStatus);
			ordRefund.setRefundStatusDesc(RefundStatusEnum.get(refundStatus).getMsg());
		}
		if(StringUtils.isNotEmpty(splitStatus)){
			ordRefund.setSplitStatus(splitStatus);
		}
		if(StringUtils.isNotEmpty(chargeOffStatus)){
			ordRefund.setChargeOffStatus(chargeOffStatus);
		}
		if(StringUtils.isNotEmpty(notifyCreditStatus)){
			ordRefund.setNotifyCreditStatus(notifyCreditStatus);
		}
		ordRefund.setUpdatedTime(LocalDateTime.now());
		return super.updateById(ordRefund);
	}

	/**
	 * 前端查询退款订单流水表(平台查询)
	 * @return
	 */
	@Override
	public QueryOrderLogRefundRespDto queryOrderLogRefundPage(Page page , QueryOrderLogRefundReqDto queryOrderLogRefundReqDto) {
		// 获取当前登录用户信息
		WoopayUser woopayUser = SecurityUtils.getUser();
		QueryWrapper queryWrapper = new QueryWrapper();
		QueryOrderLogRefundRespDto queryOrderLogRefundRespDto = new QueryOrderLogRefundRespDto();
		if(StringUtils.isNotEmpty(queryOrderLogRefundReqDto.getPrntRefundId())){//父订单号存在时，查询子订单信息
			if(StringUtils.isNotEmpty(queryOrderLogRefundReqDto.getStoreId())){
				queryWrapper.eq("store_id", queryOrderLogRefundReqDto.getStoreId());
			}
			if(StringUtils.isNotEmpty(queryOrderLogRefundReqDto.getStoreName())){
				queryWrapper.like("store_name", queryOrderLogRefundReqDto.getStoreId());
			}
			if(StringUtils.equals(woopayUser.getOrganType(), OrganTypeEnum.MERCHANT.getType())){
				if(StringUtils.isNotEmpty(woopayUser.getOrganId())){
					queryWrapper.eq("merchant_id", woopayUser.getOrganId());
				}
				// 查询门店信息
				if(StringUtils.isNotEmpty(woopayUser.getStoreId())){
					queryWrapper.eq("store_id", woopayUser.getStoreId());
				}
			}
			queryWrapper.eq("prnt_refund_id",queryOrderLogRefundReqDto.getPrntRefundId());
			queryWrapper.ne("refund_id",queryOrderLogRefundReqDto.getPrntRefundId());
			queryWrapper.orderByDesc("refund_id");
			IPage<OrderLogRefund> orderInfo = super.page(page, queryWrapper);
			List<OrderLogRefund> list = orderInfo.getRecords();
			queryOrderLogRefundRespDto.setList(list);
			queryOrderLogRefundRespDto.setNum(orderInfo.getTotal());
		}else {//父订单号不存在时，查询主订单信息
			QueryRefundReqDto queryRefundReqDto = new QueryRefundReqDto();
			BeanUtils.copyProperties(queryOrderLogRefundReqDto,queryRefundReqDto);
			if(queryOrderLogRefundReqDto.getReqTime() != null && queryOrderLogRefundReqDto.getReqTime().size()==2){
				if(StringUtils.isNotEmpty(queryOrderLogRefundReqDto.getReqTime().get(0)) && queryOrderLogRefundReqDto.getReqTime().get(0).length()>=10) {
					queryRefundReqDto.setAfterDate(queryOrderLogRefundReqDto.getReqTime().get(0).substring(0,10));
				}
				if(StringUtils.isNotEmpty(queryOrderLogRefundReqDto.getReqTime().get(1)) && queryOrderLogRefundReqDto.getReqTime().get(1).length()>=10) {
					queryRefundReqDto.setBeforeDate(queryOrderLogRefundReqDto.getReqTime().get(1).substring(0,10));
				}
			}

			if(StringUtils.equals(woopayUser.getOrganType(), OrganTypeEnum.MERCHANT.getType())){
				if(StringUtils.isNotEmpty(woopayUser.getOrganId())){
					queryRefundReqDto.setMerchantId(woopayUser.getOrganId());
				}
				if(StringUtils.isNotEmpty(woopayUser.getStoreId())){
					queryRefundReqDto.setStoreId(woopayUser.getStoreId());
				}
			}

			if(StringUtils.isNotEmpty(queryOrderLogRefundReqDto.getStoreId())){
				queryRefundReqDto.setStoreId(queryOrderLogRefundReqDto.getStoreId());
			}
			if(StringUtils.isNotEmpty(queryOrderLogRefundReqDto.getStoreName())){
				queryRefundReqDto.setStoreName(queryOrderLogRefundReqDto.getStoreName());
			}
			if(StringUtils.isNotEmpty(queryOrderLogRefundReqDto.getCustomerId())){
				queryRefundReqDto.setCustomerId(queryOrderLogRefundReqDto.getCustomerId());
			}
			Page<OrderLogRefund> listPage = baseMapper.queryPage(page,queryRefundReqDto);
			List<OrderLogRefund> list = listPage.getRecords();
			queryOrderLogRefundRespDto.setList(list);
			queryOrderLogRefundRespDto.setNum(listPage.getTotal());
		}
		return queryOrderLogRefundRespDto;
	}


	/**
	 * 前端查询退款订单流水表(商户查询)
	 * @return
	 */
	@Override
	public R queryOrderLogRefundPageM(Page page , QueryOrderLogRefundReqDto queryOrderLogRefundReqDto) {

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
		queryOrderLogRefundReqDto.setMerchantId(organId);
		//进行查询
		return R.ok(queryOrderLogRefundPage(page,queryOrderLogRefundReqDto));
	}

	@Override
	public List<OrderLogRefund> pageQueryRecon(OrderReconQueryReqDto pageQueryRecon) {
		QueryWrapper queryWrapper=new QueryWrapper();
		queryWrapper.eq("merchant_id",pageQueryRecon.getMerchantId());
		queryWrapper.eq("gallery_id", pageQueryRecon.getGalleryId());
		queryWrapper.eq("recon_date",pageQueryRecon.getReconDate());
//		queryWrapper.eq("recon_status","1"); // 对账状态
		queryWrapper.eq("refund_status", RefundStatusEnum.REFUND_SUCCESS.getCode());
		IPage<OrderLogRefund> orderInfo =super.page(new Page(pageQueryRecon.getPageNo(),pageQueryRecon.getPageSize()), queryWrapper);
		return orderInfo.getRecords();
	}

	@Override
	public List<OrderLogRefund> queryByOrderStatus(String refundStatus, String splitStatus, String chargeOffStatus,String refundType) {
		QueryWrapper queryWrapper = new QueryWrapper();
		if(StringUtils.isNotEmpty(refundStatus)){
			queryWrapper.eq("refund_status",refundStatus);
		}
		if(StringUtils.isNotEmpty(splitStatus)){
			queryWrapper.eq("split_status",splitStatus);
		}
		if(StringUtils.isNotEmpty(chargeOffStatus)){
			queryWrapper.eq("charge_off_status",chargeOffStatus);
		}
		if(StringUtils.isNotEmpty(refundType)){
			queryWrapper.eq("refund_type",refundType);
		}
		queryWrapper.le("DATE_FORMAT(CREATED_TIME,'%Y%m%d')",LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		queryWrapper.ge("DATE_FORMAT(CREATED_TIME,'%Y%m%d')",LocalDateTime.now().minus( 5, ChronoUnit.DAYS ).format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		return super.list(queryWrapper);
	}

}
