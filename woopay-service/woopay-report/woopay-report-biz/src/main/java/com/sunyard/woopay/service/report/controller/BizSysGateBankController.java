package com.sunyard.woopay.service.report.controller;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.report.entity.BizSysGateBankInfo;
import com.sunyard.woopay.service.report.service.BizSysGateBankInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description 网关银行
 * @Author : daoq.c
 * @Date : 2021/1/29 10:30
 * @Version : 1.0
 */
@RestController
@RequestMapping("/gateBank")
public class BizSysGateBankController {

    @Autowired
    private BizSysGateBankInfoService bizSysGateBankInfoService;

    /**
     * 查询网关银行
     * @param bizSysId
     * @param bizType
     * @param gateBankId
     * @return
     */
    @PostMapping("/findOne")
    public ResponseDto findOne(@RequestParam("bizSysId") String bizSysId,
                               @RequestParam("bizType") String bizType,
                               @RequestParam("gateBankId") String gateBankId){
        BizSysGateBankInfo bizSysGateBankInfo = bizSysGateBankInfoService.getOne(bizSysId, bizType, gateBankId);
		if(null != bizSysGateBankInfo){
			return ResponseDto.successResp(bizSysGateBankInfo);
		}else{
			return ResponseDto.failureResp("410001","查询无记录！");
		}
    }
}
