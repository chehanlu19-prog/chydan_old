package com.sunyard.woopay.service.recon.handler.impl;

import com.sunyard.woopay.common.core.constant.enums.BillTypeEnum;
import com.sunyard.woopay.service.recon.entity.BoaEvent;
import com.sunyard.woopay.service.recon.handler.BoaBillHandlerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Author: daoq.c
 * @DateTime: 2021/5/11 0011 17:00
 * @Description: 对账事件工厂
 */
@Slf4j
@Component
public class BoaServiceFactory {

    @Autowired
    private BoaBillAliPayHandler boaBillAliPayHandler;

    @Autowired
    private BoaBillUnionHandler boaBillUnionHandler;

    @Autowired
    private BoaBillWxPayHandler boaBillWxPayHandler;

    @Autowired
    private BoaBillZjB2CPayHandler boaBillZjB2CPayHandler;

    @Autowired
    private BoaBillZjB2BPayHandler boaBillZjB2BPayHandler;

    public BoaBillHandlerService getService(BoaEvent boaEvent){
        switch (BillTypeEnum.get(boaEvent.getEventType())) {
            case ACCT:
                return boaBillUnionHandler;
            case WXPAY:
                return boaBillWxPayHandler;
            case ALIPAY:
                return boaBillAliPayHandler;
            case ZJB2B:
                return boaBillZjB2BPayHandler;
            case ZJB2C:
                return boaBillZjB2CPayHandler;
            default:
                throw new RuntimeException("未匹配到对账事件类型");
        }
    }
}
