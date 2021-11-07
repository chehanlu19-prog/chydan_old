package com.sunyard.woopay.service.recon.controller;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.enums.MajorEventEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.EventLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.recon.dto.BillCreateRequestDto;
import com.sunyard.woopay.service.recon.dto.BoaTaskRequestDto;
import com.sunyard.woopay.service.recon.manager.BillCreateManager;
import com.sunyard.woopay.service.recon.manager.BoaTaskManager;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: daoq.c
 * @DateTime: 2021/5/10 0010 16:24
 * @Description: 对账任务事件
 */
@Slf4j
@RestController
@AllArgsConstructor
@Api(value = "boabill", tags = "对账任务事件")
public class BoaTaskController {

    @Autowired
    private BoaTaskManager boaTaskManager;
    @Autowired
    private BillCreateManager billCreateManager;

    /**
     * 对账事件任务
     * @param boaTaskRequestDto
     * @return
     */
    @Inner(false)
    @PostMapping("/boabill/task")
    @EventLog(value =  MajorEventEnum.CHEAK_ACCT)
    @ApiOperation(value = "对账事件任务", notes = "对账事件任务")
    public R boaBillTask(@RequestBody BoaTaskRequestDto boaTaskRequestDto) {
        return R.ok(boaTaskManager.execute(boaTaskRequestDto));
    }

    /**
     * 对账文件生成
     * @param billCreateRequestDto
     * @return
     */
    @Inner(false)
    @ApiOperation(value = "对账文件生成", notes = "对账文件生成")
    @PostMapping("/boabill/create")
    public R createBill(@RequestBody BillCreateRequestDto billCreateRequestDto) {
        log.info("对账单文件生成任务请求:{}", JSONUtil.toJsonStr(billCreateRequestDto));
        return R.ok(billCreateManager.boaBillCreateHandler(billCreateRequestDto));
    }
}
