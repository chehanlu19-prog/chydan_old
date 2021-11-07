package com.sunyard.woopay.service.report.controller;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.report.entity.BizSysRouteRuleInfo;
import com.sunyard.woopay.service.report.manager.RouteRuleManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description 业务系统路由
 * @Author : daoq.c
 * @Date : 2021/2/1 16:30
 * @Version : 1.0
 */
@RestController
@RequestMapping("/route")
public class BizSysRouteController {

    @Autowired
    private RouteRuleManager routeRuleManager;

    /**
     * 筛选路由规则
     * @param bizSysId
     * @param routeId
     * @return
     */
    @Inner(value = false)
    @PostMapping(value = "/findRouteRule")
    public ResponseDto<BizSysRouteRuleInfo> findAll(@RequestParam("bizSysId") String bizSysId,
                               @RequestParam("routeId") String routeId,
                               @RequestParam("gateBankId") String gateBankId,
                               @RequestParam("txnAmt") String txnAmt){
        return routeRuleManager.lookForRouteRule(bizSysId, routeId, gateBankId, txnAmt);
    }
}
