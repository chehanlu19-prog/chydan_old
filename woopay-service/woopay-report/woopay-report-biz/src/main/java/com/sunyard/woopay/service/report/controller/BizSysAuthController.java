package com.sunyard.woopay.service.report.controller;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.report.entity.BizSysMchGateConf;
import com.sunyard.woopay.service.report.service.BizSysMchGateConfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * @Description 业务系统支付权限
 * @Author : daoq.c
 * @Date : 2021/1/29 10:30
 * @Version : 1.0
 */
@RestController
@RequestMapping("/bizSysAuth")
public class BizSysAuthController {

    @Autowired
    private BizSysMchGateConfService bizSysMchGateConfService;

    /**
     * 查询业务系统所有支持的网关业务权限
     * @param bizSysId
     * @param appType
     * @return
     */
    @Inner(value = false)
    @PostMapping("/findAllPayAuth")
    public ResponseDto findAll(@RequestParam("bizSysId") String bizSysId,
							   @RequestParam("bizType") String bizType,
							   @RequestParam("appType") String appType){
        List<Map<String,String>> bizSysMchGateConfs = bizSysMchGateConfService.findBizSysAuth(bizSysId,bizType, appType);
        if(null != bizSysMchGateConfs && bizSysMchGateConfs.size()>0){
			return ResponseDto.successResp(bizSysMchGateConfs);
		}else{
			return ResponseDto.failureResp("410001","查询无记录！");
		}
    }




    /**
     * 查询网关业务权限
     * @param bizSysId
     * @param gateBankId
     * @param bizType
     * @param appType
     * @return
     */
	@Inner(value = false)
    @RequestMapping("/findOne")
    public ResponseDto<String> findOne(@RequestParam("bizSysId") String bizSysId,
                               @RequestParam("gateBankId") String gateBankId,
                               @RequestParam("bizType") String bizType,
                               @RequestParam("appType") String appType){
        BizSysMchGateConf bizSysMchGateConf = bizSysMchGateConfService.getOne(bizSysId, gateBankId, bizType, appType);
        String routeId = bizSysMchGateConf.getRouteId();
        return ResponseDto.successResp(routeId);
    }
}
