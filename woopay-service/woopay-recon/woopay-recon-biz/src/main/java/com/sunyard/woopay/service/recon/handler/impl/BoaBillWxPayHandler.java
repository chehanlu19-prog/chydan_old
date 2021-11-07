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

package com.sunyard.woopay.service.recon.handler.impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.enums.BizOrderTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.BoaStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.TradeStatusEnum;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.recon.dto.BillsDetailDataDto;
import com.sunyard.woopay.service.recon.entity.BoaBillTask;
import com.sunyard.woopay.service.recon.entity.BoaDataBills;
import com.sunyard.woopay.service.recon.entity.BoaEvent;
import com.sunyard.woopay.service.recon.handler.BoaBillHandlerService;
import com.sunyard.woopay.service.recon.service.PlatBoaPayOrderService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @Author: daoq.c
 * @DateTime: 2021/5/11 0011 17:00
 * @Description: 微信账单处理
 */
@Slf4j
@Service("WXPAY")
@AllArgsConstructor
public class BoaBillWxPayHandler implements BoaBillHandlerService {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private PlatBoaPayOrderService platBoaPayOrderService;

    @Override
    public void handlerPlatOrder(BoaEvent boaEvent, BoaBillTask boaBillTask) {
        platBoaPayOrderService.handlerPlatOrder(boaEvent, boaBillTask);
    }

    @Override
    public List<BoaDataBills> handlerUnifiedSpecBill(BoaEvent boaEvent, List<BillsDetailDataDto> billsDetailDataDtos) {
        List<BoaDataBills> boaDataBills = new ArrayList<>();
        for(BillsDetailDataDto obj : billsDetailDataDtos){
            BoaDataBills boaDataBill = new BoaDataBills();
            // 订单类型：01-支付 02-退款
            if(StringUtils.equals(obj.getOrderType(), "SUCCESS")){
                // 支付
                boaDataBill.setOrderType(BizOrderTypeEnum.SUCCESS.getCode());
                boaDataBill.setOrderAmount(new BigDecimal(obj.getOrderAmount()));
                boaDataBill.setOrderId(obj.getOrderId());
            }else if(StringUtils.equals(obj.getOrderType(), "REFUND")){
                // 退款
                boaDataBill.setOrderType(BizOrderTypeEnum.REFUND.getCode());
                boaDataBill.setOrderAmount(new BigDecimal(obj.getOrderRefAmount()));
                boaDataBill.setOrderId(obj.getRefOrderId());
            }else if(StringUtils.equals(obj.getOrderType(), "REVOKED")){
                // 退款
                boaDataBill.setOrderType(BizOrderTypeEnum.REFUND.getCode());
                boaDataBill.setOrderAmount(new BigDecimal(obj.getOrderRefAmount()));
                boaDataBill.setOrderId(obj.getRefOrderId());
            }
            boaDataBill.setId(sequence.nextNo());
            boaDataBill.setEventId(obj.getEventId());
            boaDataBill.setProcessId(obj.getProcessId());
            boaDataBill.setBoaDate(obj.getTxnDate());
            boaDataBill.setOrderData(JSONObject.toJSONString(obj));
            // 交易状态，第三方（微信、支付宝）提供的对账单中交易记录，默认为交易成功
            boaDataBill.setOrderStatus(TradeStatusEnum.SUCCESS.getCode());
            boaDataBill.setBoaStatus(BoaStatusEnum.INIT.getCode());
            boaDataBill.setCreatedTime(LocalDateTime.now());
            boaDataBills.add(boaDataBill);
        }
        return boaDataBills;
    }
}
