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

import cn.hutool.core.date.DateTime;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.codingapi.tx.annotation.TxTransaction;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.data.entity.RepayPlan;
import com.sunyard.woopay.data.mapper.OrderLogPayMapper;
import com.sunyard.woopay.data.mapper.OrderLogRefundMapper;
import com.sunyard.woopay.service.order.dto.QueryPendFundDto;
import com.sunyard.woopay.service.order.dto.req.OrderReconQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.QueryOrderLogPayReqDto;
import com.sunyard.woopay.service.order.dto.resp.QueryOrderLogPayRespDto;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
public class OrderLogPayServiceImpl extends ServiceImpl<OrderLogPayMapper, OrderLogPay> implements OrderLogPayService {

    @Value("${order.default.galleryId}")
    private String galleryId;
	@Value("${contract.whiteList:}")
	private String writeList;

    @Autowired
    private OrderLogRefundMapper orderLogRefundMapper;

    @Override
    public boolean saveInfo(OrderLogPay orderLogPay) {
        java.time.LocalDateTime currentTime = LocalDateTime.now();
        orderLogPay.setSplitStatus(SplitStatusEnum.WAIT_SPLIT.getCode());//待分账
        orderLogPay.setFunderPayStatus(FunderPayStatusEnum.NO_FUNDER_PAY.getCode());//待垫资
        orderLogPay.setRepayStatus(RepayStatusEnum.NO_REPAY.getCode());//0-不涉及 1-待还款 2-已完成 3-部分还款 4-已逾期
        orderLogPay.setOrderStatus(OrderStatusEnum.WAIT_PAY.getCode());//已下单
        orderLogPay.setChargeOffStatus(ChargeOffStatusEnum.WAIT_ACCT.getCode());//落账处理状态
        orderLogPay.setOrderSumAjustAmt(BigDecimal.ZERO);
        orderLogPay.setOrderPayAjustAmt(BigDecimal.ZERO);
        orderLogPay.setDeletedFlag(DeletedFlagEnum.DEFAULT.getCode());//未删除标记
        orderLogPay.setUpdatedTime(currentTime);
        orderLogPay.setCreatedTime(currentTime);
        // 未对账
        orderLogPay.setReconStatus("0");
        //增加贷中心更新借据及还款计划结果标志位初始状态
        orderLogPay.setReserve1(RepaymentPlanUpdateFlagEnum.INIT.getCode());
        return super.save(orderLogPay);
    }

    @Override
    public OrderLogPay queryByOrderId(String orderId, String outOrderId) {
        QueryWrapper queryWrapper = new QueryWrapper();
        if (StringUtils.isNotEmpty(orderId)) {
            queryWrapper.eq("order_id", orderId);
        }
        if (StringUtils.isNotEmpty(outOrderId)) {
            queryWrapper.eq("out_order_id", outOrderId);
        }
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public List<RepayPlan> queryRepayInfo(List orderIdList) {
        return baseMapper.queryRepayInfo(orderIdList);
    }

    @Override
    public List<OrderLogPay> pageQuery(String customerId, String merchantId, String orderStatus, int pageNo, int pageSize) {
        IPage<OrderLogPay> orderInfo = null;
        if (pageNo == 0 && pageSize == 0) {
            pageSize = 100;
        }
        QueryWrapper<OrderLogPay> queryWrapper = new QueryWrapper();
        queryWrapper.eq("customer_id", customerId);
        if (StringUtils.isNotEmpty(merchantId)) {
            queryWrapper.eq("merchant_id", merchantId);
        }
        if (StringUtils.isNotEmpty(orderStatus)) {
            if (QueryTypeEnum.WAIT_REPAY.getCode().equals(orderStatus)) {//待还款
                //TODO 查询待还款的时候 需要查询待还款/部分还款/已逾期
                queryWrapper.in("repay_status", RepayStatusEnum.WAIT_REPAY.getCode(), RepayStatusEnum.PART_REPAY.getCode(), RepayStatusEnum.OVERDUE.getCode());
                queryWrapper.eq("order_status", OrderStatusEnum.PAY_SUCCESS.getCode());
                queryWrapper.eq("biz_type", BizTypeEnum.STAGE.getCode());
                orderInfo = super.page(new Page(pageNo, pageSize), queryWrapper);
//				OrderLogRepayQueryDto orderLogRepayQueryDto = new OrderLogRepayQueryDto();
//				orderLogRepayQueryDto.setMerchantId(merchantId);
//				orderLogRepayQueryDto.setCustomerId(customerId);
                //订单状态:已完成
//				orderLogRepayQueryDto.setOrderStatus(OrderStatusEnum.PAY_SUCCESS.getCode());
                //还款状态：待还款
//				orderLogRepayQueryDto.setRepayStatus(RepayStatusEnum.WAIT_REPAY.getCode());
                //分期支付
//				orderLogRepayQueryDto.setBizType(BizTypeEnum.STAGE.getCode());
//				orderInfo = baseMapper.queryPage(new Page(pageNo, pageSize), orderLogRepayQueryDto);
                return orderInfo.getRecords();
            } else {
                if (QueryTypeEnum.REPAY_SUCCESS.getCode().equals(orderStatus)) {//已完成
//                    queryWrapper.eq("order_status", OrderStatusEnum.PAY_SUCCESS.getCode());//订单状态:已完成
//                    queryWrapper.in("repay_status", RepayStatusEnum.NO_REPAY.getCode(), RepayStatusEnum.REPAY_SUCCESS.getCode());//还款状态：已完成
					//订单状态:已退款 or 订单状态是已完成并且还款状态：0，2
					queryWrapper.and(var1 -> var1.eq("order_status", OrderStatusEnum.REFUND_SUCCESS.getCode())
					.or(var2 -> var2.eq("order_status", OrderStatusEnum.PAY_SUCCESS.getCode())
							.in("repay_status", RepayStatusEnum.NO_REPAY.getCode(), RepayStatusEnum.REPAY_SUCCESS.getCode())));
				} else if (QueryTypeEnum.OVERDUE.getCode().equals(orderStatus)) {//已逾期
                    queryWrapper.eq("order_status", OrderStatusEnum.PAY_SUCCESS.getCode());//订单状态:已完成
                    queryWrapper.eq("repay_status", RepayStatusEnum.OVERDUE.getCode());//还款状态：已逾期
                    queryWrapper.eq("biz_type", BizTypeEnum.STAGE.getCode());//分期支付
                } else {//待支付
                    queryWrapper.eq("order_status", orderStatus);
                }
            }
        }
        queryWrapper.notIn("biz_type", BizTypeEnum.REPAY.getCode());//去掉还款的订单
        queryWrapper.orderByDesc("created_time");
        orderInfo = super.page(new Page(pageNo, pageSize), queryWrapper);
        return orderInfo.getRecords();
    }

    @Override
    public List<OrderLogPay> queryByOrderStatus(String orderStatus, String funderPayStatus, String splitStatus, String chargeOffStatus) {
        QueryWrapper queryWrapper = new QueryWrapper();
        if (StringUtils.isNotEmpty(orderStatus)) {
            queryWrapper.eq("order_status", orderStatus);
        }
        if (StringUtils.isNotEmpty(funderPayStatus)) {
            queryWrapper.eq("funder_pay_status", funderPayStatus);
            queryWrapper.eq("biz_type", BizTypeEnum.STAGE.getCode());
        }
        if (StringUtils.isNotEmpty(splitStatus)) {
            queryWrapper.eq("split_status", splitStatus);
        }
        if (StringUtils.isNotEmpty(chargeOffStatus)) {
            queryWrapper.eq("charge_off_status", chargeOffStatus);
        }
        queryWrapper.le("DATE_FORMAT(CREATED_TIME,'%Y%m%d')", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
        queryWrapper.ge("DATE_FORMAT(CREATED_TIME,'%Y%m%d')", LocalDateTime.now().minus(5, ChronoUnit.DAYS).format(DateTimeFormatter.ofPattern("yyyyMMdd")));
        return super.list(queryWrapper);
    }

    @Override
    public List<OrderLogPay> queryRepayByOrderStatus(String orderStatus, String chargeOffStatus) {
        QueryWrapper queryWrapper = new QueryWrapper();
        if (StringUtils.isNotEmpty(orderStatus)) {
            queryWrapper.eq("order_status", orderStatus);
        }
        if (StringUtils.isNotEmpty(chargeOffStatus)) {
            queryWrapper.eq("charge_off_status", chargeOffStatus);
        }
        queryWrapper.isNull("prnt_order_id");
        queryWrapper.le("DATE_FORMAT(CREATED_TIME,'%Y%m%d')", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
        queryWrapper.ge("DATE_FORMAT(CREATED_TIME,'%Y%m%d')", LocalDateTime.now().minus(5, ChronoUnit.DAYS).format(DateTimeFormatter.ofPattern("yyyyMMdd")));
        return super.list(queryWrapper);
    }

    /**
     * 更新支付订单状态
     *
     * @return
     */
    @Override
    public boolean updateOrderStatus(String orderId, String orderStatus, String msg) {
        OrderLogPay ordPay = new OrderLogPay();
        ordPay.setOrderId(orderId);
        if (StringUtils.isNotEmpty(orderStatus)) {
            ordPay.setOrderStatus(orderStatus);
        }
        if (StringUtils.isNotEmpty(msg)) {
            ordPay.setOrderStatusDesc(msg);
        }
        ordPay.setUpdatedTime(LocalDateTime.now());
        return super.updateById(ordPay);
    }


    /**
     * 前端查询支付订单流水表(平台查询)
     *
     * @return
     */
    @Override
    public QueryOrderLogPayRespDto queryOrderLogPayPage(Page page, QueryOrderLogPayReqDto queryOrderLogPayReqDto) {
        // 订单查询条件
        QueryWrapper queryWrapper = new QueryWrapper();

        WoopayUser woopayUser = SecurityUtils.getUser();
        if (StringUtils.equals(woopayUser.getOrganType(), OrganTypeEnum.MERCHANT.getType())) {
            if (StringUtils.isNotEmpty(woopayUser.getOrganId())) {
                queryWrapper.eq("merchant_id", woopayUser.getOrganId());
            }
            // 查询门店信息
            if (StringUtils.isNotEmpty(woopayUser.getStoreId())) {
                queryWrapper.eq("store_id", woopayUser.getStoreId());
            }
        }
        if (StringUtils.isNotEmpty(queryOrderLogPayReqDto.getOrderId())) {
            queryWrapper.like("order_id", queryOrderLogPayReqDto.getOrderId());
        }
        if (StringUtils.isNotEmpty(queryOrderLogPayReqDto.getOutOrderId())) {
            queryWrapper.like("out_order_id", queryOrderLogPayReqDto.getOutOrderId());
        }
        if (queryOrderLogPayReqDto.getRequestTime() != null && queryOrderLogPayReqDto.getRequestTime().size() == 2) {
            if (StringUtils.isNotEmpty(queryOrderLogPayReqDto.getRequestTime().get(0)) && queryOrderLogPayReqDto.getRequestTime().get(0).length() >= 10) {
                String afterDate = queryOrderLogPayReqDto.getRequestTime().get(0).substring(0, 10);
                queryWrapper.ge("DATE_FORMAT(REQUEST_TIME,'%Y-%m-%d')", afterDate);
            }
            if (StringUtils.isNotEmpty(queryOrderLogPayReqDto.getRequestTime().get(1)) && queryOrderLogPayReqDto.getRequestTime().get(1).length() >= 10) {
                String beforeDate = queryOrderLogPayReqDto.getRequestTime().get(1).substring(0, 10);
                queryWrapper.le("DATE_FORMAT(REQUEST_TIME,'%Y-%m-%d')", beforeDate);
            }
        }
        if (StringUtils.isNotEmpty(queryOrderLogPayReqDto.getMerchantId())) {
            queryWrapper.like("merchant_id", queryOrderLogPayReqDto.getMerchantId());
        }
        if (StringUtils.isNotEmpty(queryOrderLogPayReqDto.getMerchantName())) {
            queryWrapper.like("merchant_name", queryOrderLogPayReqDto.getMerchantName());
        }
        if (StringUtils.isNotEmpty(queryOrderLogPayReqDto.getOrderStatus())) {
            queryWrapper.eq("order_status", queryOrderLogPayReqDto.getOrderStatus());
        }
        if (StringUtils.isNotEmpty(queryOrderLogPayReqDto.getStoreId())) {
            queryWrapper.eq("store_id", queryOrderLogPayReqDto.getStoreId());
        }
        if (StringUtils.isNotEmpty(queryOrderLogPayReqDto.getStoreName())) {
            queryWrapper.like("store_name", queryOrderLogPayReqDto.getStoreName());
        }
        if (StringUtils.isNotEmpty(queryOrderLogPayReqDto.getCustomerId())) {
            queryWrapper.eq("customer_id", queryOrderLogPayReqDto.getCustomerId());
        }
        queryWrapper.notIn("biz_type", BizTypeEnum.REPAY.getCode());//去掉还款的订单
        //区分线上/线下
        if (queryOrderLogPayReqDto.getBizScenes().equals(BizScenesEnum.ONLINE.getCode())) {
            //线上
            queryWrapper.eq("biz_scenes", BizScenesEnum.ONLINE.getCode());
        } else {
            queryWrapper.ne("biz_scenes", BizScenesEnum.ONLINE.getCode());
        }
        queryWrapper.orderByDesc("order_id");
        IPage<OrderLogPay> orderInfo = super.page(page, queryWrapper);
        List<OrderLogPay> list = orderInfo.getRecords();
        QueryOrderLogPayRespDto queryOrderLogPayRespDto = new QueryOrderLogPayRespDto();
        queryOrderLogPayRespDto.setList(list);
        queryOrderLogPayRespDto.setNum(orderInfo.getTotal());
        return queryOrderLogPayRespDto;
    }


    /**
     * 前端查询支付订单流水表(商户查询)
     *
     * @return
     */
    @Override
    public R queryOrderLogPayPageM(Page page, QueryOrderLogPayReqDto queryOrderLogPayReqDto) {
        //获取当前登录用户信息
        WoopayUser woopayUser = SecurityUtils.getUser();
        if (woopayUser == null || woopayUser.getOrganId() == null || woopayUser.getOrganType() == null) {
            //登录用户信息未获取到，返回访问权限不足
            return R.failed("访问权限不足");
        }
        String organId = woopayUser.getOrganId();
        String organType = woopayUser.getOrganType();
        //商户查询时,只查询商户编号为当前机构编号的数据
        if (!organType.equals("M")) {
            //登录的用户不属于商户类型
            return R.failed("访问权限不足");
        }
        queryOrderLogPayReqDto.setMerchantId(organId);
        //区分线上00/线下10

        //进行查询
        return R.ok(queryOrderLogPayPage(page, queryOrderLogPayReqDto));
    }

    @Override
    public List<OrderLogPay> pageQueryRecon(OrderReconQueryReqDto orderReconQueryReqDto) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("merchant_id", orderReconQueryReqDto.getMerchantId());
        queryWrapper.eq("gallery_id", orderReconQueryReqDto.getGalleryId());
        queryWrapper.eq("recon_date", orderReconQueryReqDto.getReconDate());
//		queryWrapper.eq("recon_status","1"); // 对账成功
        queryWrapper.in("order_status", OrderStatusEnum.PAY_SUCCESS.getCode(), OrderStatusEnum.REFUND_SUCCESS.getCode());
        IPage<OrderLogPay> orderInfo = super.page(new Page(orderReconQueryReqDto.getPageNo(), orderReconQueryReqDto.getPageSize()), queryWrapper);
        return orderInfo.getRecords();
    }

    @Override
    public List<OrderLogPay> queryTimeOutOrderClose() {
  /*      QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.in("order_status", OrderStatusEnum.WAIT_PAY.getCode(),OrderStatusEnum.PAYING.getCode());
        queryWrapper.le("DATE_FORMAT(PAY_ORDER_OVERTIME,'%Y%m%d%H%i%s')", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
        queryWrapper.orderByDesc("order_id");
        IPage<OrderLogPay> orderInfo = super.page(new Page(0, 100L), queryWrapper);*/
        //return orderInfo.getRecords();
        return baseMapper.timeOutOrderClose();
    }

    @Override
    public OrderLogPay payOrderQueryByPlanId(String repayPlanId) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("repay_plan_id", repayPlanId);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public boolean saveRepayInfo(OrderLogPay orderLogPay) {
        java.time.LocalDateTime currentTime = LocalDateTime.now();
        orderLogPay.setGalleryId(galleryId);
        orderLogPay.setOrderStatus(OrderStatusEnum.WAIT_PAY.getCode());//已下单
        orderLogPay.setChargeOffStatus(ChargeOffStatusEnum.WAIT_ACCT.getCode());//落账处理状态
        orderLogPay.setOrderSumAjustAmt(BigDecimal.ZERO);
        orderLogPay.setOrderPayAjustAmt(BigDecimal.ZERO);
        orderLogPay.setFunderPayStatus(null);//资方垫资状态
        orderLogPay.setFunderPayAmt(null);//资方垫资金额
        //orderLogPay.setSplitStatus(null);//分账状态
        orderLogPay.setRepayStatus(null);//还款状态
        orderLogPay.setDeletedFlag(DeletedFlagEnum.DEFAULT.getCode());//未删除标记
        orderLogPay.setUpdatedTime(currentTime);
        orderLogPay.setCreatedTime(currentTime);
        //增加贷中心更新借据及还款计划结果标志位初始状态
        orderLogPay.setReserve1(RepaymentPlanUpdateFlagEnum.INIT.getCode());
        return super.save(orderLogPay);
    }

    @Override
    public OrderLogPay queryByOrderIdSourceId(String orderId, String outOrderId, String sourceId) {
        QueryWrapper queryWrapper = new QueryWrapper();
        if (StringUtils.isNotEmpty(orderId)) {
            queryWrapper.eq("order_id", orderId);
        }
        if (StringUtils.isNotEmpty(outOrderId)) {
            queryWrapper.eq("out_order_id", outOrderId);
        }
        if (StringUtils.isNotEmpty(outOrderId)) {
            queryWrapper.eq("source_id", sourceId);
        }
        return baseMapper.selectOne(queryWrapper);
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
        if (StringUtils.isNotEmpty(orderLogPay.getRespCode())) {
            ordPay.setRespCode(orderLogPay.getRespCode());
        }
        if (StringUtils.isNotEmpty(orderLogPay.getRespMsg())) {
            ordPay.setRespMsg(orderLogPay.getRespMsg());
        }
        ordPay.setUpdatedTime(LocalDateTime.now());
        return super.updateById(ordPay);
    }

    @Override
    public List<OrderLogPay> querySubList(String prntOrderId) {
        QueryWrapper queryWrapper = new QueryWrapper();
        if (StringUtils.isNotEmpty(prntOrderId)) {
            queryWrapper.eq("prnt_order_id", prntOrderId);
            queryWrapper.ne("order_id", prntOrderId);
        }
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public void updateRepaymentPlanUpdateFlag(List<OrderLogPay> repaymentPlanUpdateOrders, String flag,String repaynotifyStatus) {
        for (OrderLogPay orderLogPay : repaymentPlanUpdateOrders) {
            OrderLogPay ordPay = new OrderLogPay();
            if(StringUtils.isNotEmpty(flag)){
				ordPay.setReserve1(flag);
			}
            if(StringUtils.isNotEmpty(repaynotifyStatus)){
				ordPay.setRepayNotifyStatus(repaynotifyStatus);
			}
            ordPay.setOrderId(orderLogPay.getOrderId());
            baseMapper.updateById(ordPay);
        }
    }

    @Override
    public List<OrderLogPay> selectOrdersByReserve1(String reserve1) {
        QueryWrapper queryWrapper = new QueryWrapper();
        if (StringUtils.isNotEmpty(reserve1)) {
            queryWrapper.eq("RESERVE1", reserve1);
			queryWrapper.eq("order_status", OrderStatusEnum.PAY_SUCCESS.getCode());
        }
        return baseMapper.selectList(queryWrapper);
    }

	@Override
	public List<OrderLogPay> custFirstPay(String customerId, String merchantId, String orderStatus, String bizType, String nowDate,String orderId) {
		QueryWrapper custWq = new QueryWrapper();
		if(StringUtils.isNotEmpty(customerId)){
			custWq.eq("customer_id",customerId);
		}
		if(StringUtils.isNotEmpty(merchantId)){
			custWq.eq("merchant_id",merchantId);
		}else{
			custWq.ne("merchant_id",writeList);
		}
		if(StringUtils.isNotEmpty(orderStatus)){
			custWq.eq("order_status", orderStatus);
		}
		if(StringUtils.isNotEmpty(bizType)){
			custWq.eq("biz_type",bizType);
			if(BizTypeEnum.REPAY.getCode().equals(bizType)){
				custWq.eq("order_id",orderId);
			}
		}
		if(StringUtils.isNotEmpty(nowDate)){
			custWq.eq("trading_date", nowDate);
		}
		return baseMapper.selectList(custWq);
	}

	@Override
	public Integer custFirstRepay(String merchantId,String nowDate) {
    	return baseMapper.custFirstRepay(merchantId,nowDate);
	}

	@Override
	public List<OrderLogPay> storeFirstPay(String merchantId, String storeId, String orderStatus,String bizType, String nowDate) {
		QueryWrapper mchWq = new QueryWrapper();
		if(StringUtils.isNotEmpty(merchantId)){
			mchWq.eq("merchant_id",merchantId);
		}
		if(StringUtils.isNotEmpty(storeId)){
			mchWq.eq("store_id", storeId);
		}
		if(StringUtils.isNotEmpty(orderStatus)){
			mchWq.eq("order_status", orderStatus);
		}
		if(StringUtils.isNotEmpty(bizType)){
			mchWq.eq("biz_type",bizType);
		}
		if(StringUtils.isNotEmpty(nowDate)){
			mchWq.eq("trading_date", nowDate);
		}
		mchWq.in("biz_scenes",BizScenesEnum.PASSIVE_SCAN.getCode(),BizScenesEnum.INITIATIVE_SCAN_DYNAMIC.getCode(),BizScenesEnum.INITIATIVE_SCAN_STATIC.getCode());
		return baseMapper.selectList(mchWq);
	}

	/**
	 * 查询当日在逾期状态订单数
	 * @return
	 */
	@Override
	public List<OrderLogPay> todayOvdOrder() {
		QueryWrapper ovdWq = new QueryWrapper();
		ovdWq.eq("repay_status",RepayStatusEnum.OVERDUE.getCode());
		ovdWq.eq("order_status",OrderStatusEnum.PAY_SUCCESS.getCode());
		return baseMapper.selectList(ovdWq);
	}

	/**
	 * 查询原订单是否在当日首次还款
	 * @return
	 */
	@Override
	public List<OrderLogPay> firstRepayOrder(String orderId,String nowDate) {
		QueryWrapper ovdWq = new QueryWrapper();
		ovdWq.eq("order_status",OrderStatusEnum.PAY_SUCCESS.getCode());
		ovdWq.eq("repay_ori_order_id",orderId);
		if(StringUtils.isNotEmpty(nowDate)){
			ovdWq.eq("trading_date", nowDate);
		}
		return baseMapper.selectList(ovdWq);
	}

	@Override
	public List<OrderLogPay> ovdRepayOrderNum(String nowDate,String orderId) {
		return baseMapper.ovdRepayOrderNum(nowDate,orderId);
	}

	@Override
	@TxTransaction
	@Transactional(rollbackFor = Exception.class)
	public R updateDepositStatusById(String orderId) {

		UpdateWrapper<OrderLogPay> updateWrapper = new UpdateWrapper<>();
		updateWrapper.eq("order_id", orderId)
				.set("deposit_loan_status", DepositLoanStatusEnum.LOAN_DENY.getCode())
				.set("UPDATED_TIME", LocalDateTime.now());
		int update = baseMapper.update(null, updateWrapper);
		if (update > 0){
			return R.ok();
		}
		return R.failed();
	}

    @Override
    public Rresult queryPendFund(OrderLogPay orderLogPay) {
        WoopayUser woopayUser=SecurityUtils.getUser();
        QueryPendFundDto queryPendFundDto=new QueryPendFundDto();
        if(StringUtils.isEmpty(orderLogPay.getMerchantId())){
            return Rresult.failed("FAIL","无权查看");
        }
        if(!orderLogPay.getMerchantId().equals(woopayUser.getOrganId())){
            return Rresult.failed("FAIL","无权查看");
        }
        //当日交易金额，交易笔数
        QueryWrapper queryWrapperPay=new QueryWrapper<>();
        queryWrapperPay.in("biz_type",BizTypeEnum.STAGE.getCode(),BizTypeEnum.ALL.getCode());
        queryWrapperPay.eq("MERCHANT_ID",orderLogPay.getMerchantId());
        queryWrapperPay.in("order_status",OrderStatusEnum.PAY_SUCCESS.getCode(),OrderStatusEnum.REFUND_SUCCESS.getCode(),OrderStatusEnum.REFUNDING.getCode());
		queryWrapperPay.eq("DATE_FORMAT(REQUEST_TIME,'%Y%m%d')", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
		List<OrderLogPay> listPay=this.baseMapper.selectList(queryWrapperPay);
        BigDecimal tradAmount=BigDecimal.ZERO;
        if(listPay.size()>0){
			for(OrderLogPay pay:listPay){
				tradAmount=tradAmount.add(pay.getOrderSumAmt());
			}
		}
        queryPendFundDto.setTradNum(String.valueOf(listPay.size()));
        queryPendFundDto.setTradAmount(tradAmount);
        //当日退款金额，退款笔数
        QueryWrapper queryWrapperRefund=new QueryWrapper<>();
		queryWrapperRefund.eq("MERCHANT_ID",orderLogPay.getMerchantId());
        queryWrapperRefund.eq("refund_type",RefundTypeEnum.PAY.getCode());
		queryWrapperRefund.eq("refund_status",RefundStatusEnum.REFUND_SUCCESS.getCode());
		queryWrapperRefund.eq("DATE_FORMAT(REQ_TIME,'%Y%m%d')", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
        List<OrderLogRefund> listRefund=orderLogRefundMapper.selectList(queryWrapperRefund);
        BigDecimal refundAmount=BigDecimal.ZERO;
        if(listRefund.size()>0){
			for(OrderLogRefund pay:listRefund){
				refundAmount=refundAmount.add(pay.getOrderSumAmt());
			}
		}
        queryPendFundDto.setRefundNum(String.valueOf(listRefund.size()));
        queryPendFundDto.setRefundAmount(refundAmount);
        return Rresult.ok(queryPendFundDto);
    }

}
