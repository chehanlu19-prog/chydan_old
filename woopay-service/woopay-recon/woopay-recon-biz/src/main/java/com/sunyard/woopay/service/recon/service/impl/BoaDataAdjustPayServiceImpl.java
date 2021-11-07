package com.sunyard.woopay.service.recon.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.service.order.po.MchOrdOnlinePayLog;
import com.sunyard.woopay.service.order.po.RefOrdOnlineLog;
import com.sunyard.woopay.service.recon.entity.BoaResultDetail;
import com.sunyard.woopay.service.recon.service.BoaDataAdjustPayService;
import com.sunyard.woopay.service.recon.service.BoaResultDetailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 对账单调账
 *
 * @author daoq.c
 * @date 2021-05-10 16:04:15
 */
@Slf4j
@Service
public class BoaDataAdjustPayServiceImpl implements BoaDataAdjustPayService {

    @Autowired
    private BoaResultDetailService boaResultDetailService;

    @Override
    public void handlerPayStatusDiff(BoaResultDetail boaResultDetail) {

        JSONObject platOrderData = JSONObject.parseObject(boaResultDetail.getPlatOrderData().toString());
        MchOrdOnlinePayLog mchOrdOnlinePayLog = JSONObject.toJavaObject(platOrderData, MchOrdOnlinePayLog.class);

        /*// 修改订单交易状态为成功
        mchOrdOnlinePayLog.setTxnStatus(TradeStatusEnum.SUCCESS.getCode());
        R result = boaOrderFeign.updatePayOrder(mchOrdOnlinePayLog);
        if(result.getCode() == 1){
            // 更新失败
            throw new BoaException("40004", result.getMsg());
        }*/

        // TODO 存放队列，进行更新订单状态，记账补账处理。订单处理完成后，监听调账结果，修改状态及重新汇总


        // 更新对账结果明细（调账状态：处理中）
        boaResultDetail.setIsHandler("10");
        boaResultDetail.setUpdatedTime(LocalDateTime.now());
        boaResultDetailService.updateById(boaResultDetail);
    }

    @Override
    public void handlerRefundStatusDiff(BoaResultDetail boaResultDetail) {
        JSONObject platOrderData = JSONObject.parseObject(boaResultDetail.getPlatOrderData().toString());
        RefOrdOnlineLog refOrdOnlineLog = JSONObject.toJavaObject(platOrderData, RefOrdOnlineLog.class);

        // TODO 存放队列，进行更新订单状态。订单处理完成后，监听调账结果，修改状态及重新汇总


        // 更新对账结果明细（调账状态：处理中）
        boaResultDetail.setIsHandler("10");
        boaResultDetail.setUpdatedTime(LocalDateTime.now());
        boaResultDetailService.updateById(boaResultDetail);
    }


    @Override
    public void handlerPayAmtDiff(BoaResultDetail boaResultDetail) {

    }

    @Override
    public void handlerRefundAmtDiff(BoaResultDetail boaResultDetail) {

    }
}
