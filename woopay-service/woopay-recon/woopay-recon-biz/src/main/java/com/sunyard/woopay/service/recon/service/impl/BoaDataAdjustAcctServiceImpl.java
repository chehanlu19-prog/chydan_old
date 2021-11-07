package com.sunyard.woopay.service.recon.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.service.order.po.RefOrdOnlineLog;
import com.sunyard.woopay.service.recon.entity.BoaResultDetail;
import com.sunyard.woopay.service.recon.service.BoaDataAdjustAcctService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 对账单调账
 *
 * @author daoq.c
 * @date 2021-05-10 16:04:15
 */
@Slf4j
@Service
public class BoaDataAdjustAcctServiceImpl implements BoaDataAdjustAcctService {

    @Override
    public void handlerPayStatusDiff(BoaResultDetail boaResultDetail) {
        JSONObject platOrderData = JSONObject.parseObject(boaResultDetail.getPlatOrderData().toString());
        RefOrdOnlineLog refOrdOnlineLog = JSONObject.toJavaObject(platOrderData, RefOrdOnlineLog.class);
    }

    @Override
    public void handlerRefundStatusDiff(BoaResultDetail boaResultDetail) {
        JSONObject platOrderData = JSONObject.parseObject(boaResultDetail.getPlatOrderData().toString());
        RefOrdOnlineLog refOrdOnlineLog = JSONObject.toJavaObject(platOrderData, RefOrdOnlineLog.class);
    }


    @Override
    public void handlerRefundAmtDiff(BoaResultDetail boaResultDetail) {

    }

    @Override
    public void handlerPayAmtDiff(BoaResultDetail boaResultDetail) {

    }
}
