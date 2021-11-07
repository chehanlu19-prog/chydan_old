package com.sunyard.woopay.service.recon.controller;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.recon.dto.BoaAdjustRequestDto;
import com.sunyard.woopay.service.recon.manager.BoaAdjustManager;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 对账调度任务
 * @author daoq.c
 * @date 2021-05-13 14:48:06
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/boa" )
@Api(value = "boahandler", tags = "对账调度任务")
public class BoaAdjustController {

    @Autowired
    private BoaAdjustManager boaAdjustManager;

    /**
     * 对账结果调账
     * @param boaAdjustRequestDto
     * @return
     */
    @Inner(false)
    @ApiOperation(value = "对账结果调账", notes = "对账结果调账")
    @PostMapping("/handler/adjust")
    public R boaAdjust(@RequestBody BoaAdjustRequestDto boaAdjustRequestDto) {
        return R.ok(boaAdjustManager.boaAdjustHandler(boaAdjustRequestDto));
    }



}
