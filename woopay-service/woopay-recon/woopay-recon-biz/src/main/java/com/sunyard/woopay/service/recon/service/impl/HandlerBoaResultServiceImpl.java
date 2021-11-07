package com.sunyard.woopay.service.recon.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.BillBelongEnum;
import com.sunyard.woopay.common.core.constant.enums.BoaStatusEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import com.sunyard.woopay.service.order.po.OrdLog;
import com.sunyard.woopay.service.order.po.RefOrdLog;
import com.sunyard.woopay.service.recon.entity.BoaBillTask;
import com.sunyard.woopay.service.recon.entity.BoaEvent;
import com.sunyard.woopay.service.recon.entity.BoaResultDetail;
import com.sunyard.woopay.service.recon.service.BoaResultDetailService;
import com.sunyard.woopay.service.recon.service.HandlerBoaResultService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author: daoq.c
 * @DateTime: 2021/7/21 0010 20:28
 * @Description: 处理对账结果明细，更新对账状态至订单
 */
@Slf4j
@Service
public class HandlerBoaResultServiceImpl implements HandlerBoaResultService {

    @Autowired
    private BoaResultDetailService boaResultDetailService;

    @Autowired
    private WoopayOrderFeign woopayOrderFeign;

    @Override
    public void updateBoaResult(BoaEvent boaEvent, BoaBillTask boaBillTask) {
        // 更新对账结果到支付订单
        handlerPayOrder(boaBillTask);
        // 更新对账结果到退款订单
        handlerRefundOrder(boaBillTask);
    }

    private void handlerPayOrder(BoaBillTask boaBillTask){
        int count = boaResultDetailService.count(
                Wrappers.lambdaQuery(BoaResultDetail.class)
                        .eq(BoaResultDetail::getEventId, boaBillTask.getEventId())
                        .eq(BoaResultDetail::getProcessId, boaBillTask.getId())
                        .eq(BoaResultDetail::getBoaDate, boaBillTask.getBoaDate())
                        .eq(BoaResultDetail::getDataBelong, BillBelongEnum.PLAT.getCode())
                        .eq(BoaResultDetail::getOrderType, "01")
                        .notIn(BoaResultDetail::getBoaStatus, BoaStatusEnum.UNILATERAL.getCode()));
        for(int i=0; i<count; i+=500){
            // 批量处理
            List<OrdLog> ordLogs = new ArrayList<>();
            List<BoaResultDetail> boaResultDetails = boaResultDetailService.pageBoaResultDetail(500, i, "01", boaBillTask);
            for(BoaResultDetail boaResultDetail : boaResultDetails){
                OrdLog ordLog = new OrdLog();
                ordLog.setChnReqPayOrdId(boaResultDetail.getOrderId());
                ordLog.setChkStatus(boaResultDetail.getBoaStatus());
                ordLog.setChkDate(boaResultDetail.getBoaDate());
                ordLogs.add(ordLog);
            }
            // 批量更新订单主表对账状态
            R result = woopayOrderFeign.updateOrdLog(ordLogs, SecurityConstants.FROM_IN);
            if(result.getCode()==1){
                throw new RuntimeException("批量更新支付订单主表对账状态，失败");
            }
        }
    }

    private void handlerRefundOrder(BoaBillTask boaBillTask){
        int count = boaResultDetailService.count(
                Wrappers.lambdaQuery(BoaResultDetail.class)
                        .eq(BoaResultDetail::getEventId, boaBillTask.getEventId())
                        .eq(BoaResultDetail::getProcessId, boaBillTask.getId())
                        .eq(BoaResultDetail::getBoaDate, boaBillTask.getBoaDate())
                        .eq(BoaResultDetail::getDataBelong, BillBelongEnum.PLAT.getCode())
                        .eq(BoaResultDetail::getOrderType, "02")
                        .notIn(BoaResultDetail::getBoaStatus, BoaStatusEnum.UNILATERAL.getCode()));
        for(int i=0; i<count; i+=500){
            // 批量处理
            List<RefOrdLog> refOrdLogs = new ArrayList<>();
            List<BoaResultDetail> boaResultDetails = boaResultDetailService.pageBoaResultDetail(500, i, "02", boaBillTask);
            for(BoaResultDetail boaResultDetail : boaResultDetails){
                RefOrdLog refOrdLog = new RefOrdLog();
                refOrdLog.setRefOrdId(boaResultDetail.getOrderId());
                refOrdLog.setChkStatus(boaResultDetail.getBoaStatus());
//                refOrdLog.setChkDate(boaResultDetail.getBoaDate());
                refOrdLogs.add(refOrdLog);
            }
            // 批量更新退款订单主表对账状态
            R result = woopayOrderFeign.updateRefOrdLog(refOrdLogs, SecurityConstants.FROM_IN);
            if(result.getCode()==1){
                throw new RuntimeException("批量更新退款订单主表对账状态，失败");
            }
        }
    }


}
