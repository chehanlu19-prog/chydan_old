package com.sunyard.woopay.service.merchant.manager.controller;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.account.dto.provide.trade.RefundProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.RefundQueryProvideReqDto;
import com.sunyard.woopay.service.merchant.manager.service.RefundAccountService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/10 0010 13:59
 * @Description: 退款类接口
 */
@Slf4j
@RestController
@RequestMapping("/")
@Api(value = "refund", tags = "退款下账")
public class RefundAccountController {

    @Autowired
    private RefundAccountService refundService;

    /**
     * 退款下账创建
     * @param req
     * @return
     */
    @Inner(false)
    @PostMapping("/refund/create")
    public ResponseDto create(@RequestBody RefundProvideReqDto req){
        log.info("请求数据：{}", JSONObject.toJSON(req));
        return refundService.create(req);
    }

    /**
     * 退款下账查询
     * @param req
     * @return
     */
    @Inner(false)
    @PostMapping("/refund/query")
    public ResponseDto refund(@RequestBody RefundQueryProvideReqDto req){
        log.info("请求数据：{}", JSONObject.toJSON(req));
        return refundService.query(req);
    }

}
