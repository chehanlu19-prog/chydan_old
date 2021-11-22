package com.sunyard.woopay.service.core.controller;

import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.service.core.dto.CustomerSyncDto;
import com.sunyard.woopay.service.core.service.CustomerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description: 客户相关请求
 * @author: jiaB.Jin
 * @create: 2021-11-22 10:29
 **/
@RestController
@RequestMapping("/customer")
@Api(value = "customer",tags = "客户相关操作")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @SysLog("客户信息同步")
    @ApiOperation("客户信息同步")
    @PostMapping(value = "/sync")
    public ApiRespContentDto sync(@RequestBody ApiReqDto<CustomerSyncDto> apiReqDto){
        return customerService.sync(apiReqDto);
    }
}
