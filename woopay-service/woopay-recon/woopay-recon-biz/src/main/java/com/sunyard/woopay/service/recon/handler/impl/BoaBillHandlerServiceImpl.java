package com.sunyard.woopay.service.recon.handler.impl;

import com.sunyard.woopay.service.recon.dto.BillsDetailDataDto;
import com.sunyard.woopay.service.recon.entity.BoaBillTask;
import com.sunyard.woopay.service.recon.entity.BoaDataBills;
import com.sunyard.woopay.service.recon.entity.BoaEvent;
import com.sunyard.woopay.service.recon.handler.BoaBillHandlerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author: daoq.c
 * @DateTime: 2021/5/11 0011 17:00
 * @Description: 对账事件实现
 */
@Service("boaBillHandlerService")
public class BoaBillHandlerServiceImpl implements BoaBillHandlerService {

    @Autowired
    private BoaServiceFactory boaServiceFactory;

    @Override
    public void handlerPlatOrder(BoaEvent boaEvent, BoaBillTask boaBillTask) {
        boaServiceFactory.getService(boaEvent).handlerPlatOrder(boaEvent, boaBillTask);
    }

    @Override
    public List<BoaDataBills> handlerUnifiedSpecBill(BoaEvent boaEvent, List<BillsDetailDataDto> billsDetailDataDtos) {
        return boaServiceFactory.getService(boaEvent).handlerUnifiedSpecBill(boaEvent, billsDetailDataDtos);
    }
}
