package com.sunyard.woopay.service.merchant.manager.controller;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.account.dto.provide.trade.CombinedDepositsProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.CombinedDepositsQueryProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.DepositsProvideReqDto;
import com.sunyard.woopay.service.merchant.manager.service.DepositsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/7 0007 13:54
 * @Description: 支付充值
 */
@Slf4j
@RestController
public class DepositController {

    @Autowired
    private DepositsService depositsService;

    /**
     * 支付充值创建
     * @param req
     * @return
     */
    @Inner(false)
    @PostMapping("/deposit/create")
    public ResponseDto create(@RequestBody DepositsProvideReqDto req){
        log.info("请求数据：{}", JSONObject.toJSON(req));
        return depositsService.create(req);
    }


    /**
     * 合并支付充值创建
     * @param req
     * @return
     */
    @Inner(false)
    @PostMapping("/deposit/combined/create")
    public ResponseDto combinedCreate(@RequestBody CombinedDepositsProvideReqDto req){
        log.info("请求数据：{}", JSONObject.toJSON(req));
        return depositsService.combinedCreate(req);
    }


    /**
     * 合并支付充值查询
     * @param req
     * @return
     */
    @Inner(false)
    @PostMapping("/deposit/combined/query")
    public ResponseDto combinedQuery(@RequestBody CombinedDepositsQueryProvideReqDto req){
        log.info("请求数据：{}", JSONObject.toJSON(req));
        ResponseDto responseDto = depositsService.combinedQuery(req);

        log.info("响应数据：{}", JSONObject.toJSON(responseDto));
        return responseDto;
    }
}


