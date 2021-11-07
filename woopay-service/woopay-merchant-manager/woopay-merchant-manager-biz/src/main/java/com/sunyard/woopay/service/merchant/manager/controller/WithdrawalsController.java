package com.sunyard.woopay.service.merchant.manager.controller;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.account.dto.provide.trade.WithdrawalsProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.WithdrawalsQueryProvideReqDto;
import com.sunyard.woopay.service.merchant.manager.service.WithdrawalsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/7 0007 13:54
 * @Description: 提现
 */
@Slf4j
@RestController
public class WithdrawalsController {

    @Autowired
    private WithdrawalsService withdrawalsService;

    /**
     * 提现创建
     * @param req
     * @return
     */
    @Inner(false)
    @PostMapping("/withdrawals/create")
    public ResponseDto create(@RequestBody WithdrawalsProvideReqDto req){
        log.info("请求数据：{}", JSONObject.toJSON(req));
        return withdrawalsService.create(req);
    }

    /**
     * 提现查询
     * @param req
     * @return
     */
    @Inner(false)
    @PostMapping("/withdrawals/query")
    public ResponseDto query(@RequestBody WithdrawalsQueryProvideReqDto req){
        log.info("请求数据：{}", JSONObject.toJSON(req));
        return withdrawalsService.query(req);
    }
}


