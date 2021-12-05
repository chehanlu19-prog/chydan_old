package com.sunyard.woopay.service.core.controller;

import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.ApiSign;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.UserQuotaDto;
import com.sunyard.woopay.service.core.dto.UserQuotaResultDto;
import com.sunyard.woopay.service.core.service.UserQuotaService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @description: 用户授信相关Controller
 * @author: jiaB.Jin
 * @create: 2021-11-22 14:03
 **/
@RestController
@Api(value = "用户授信相关Controller",tags = "/user")
@RequestMapping(value = "/core/user/quota")
public class CoreUserQuotaController {

    @Resource
    private CoreFeign coreFeign;

    @Autowired
    private UserQuotaService userQuotaService;

    @SysLog("用户授信")
    @ApiOperation("用户授信")
    @PostMapping("/apply")
	@ApiSign
    @Inner(value = false)
    public ApiRespDto<UserQuotaResultDto> apply(@RequestBody ApiReqDto<UserQuotaDto> apiReqDto){
        return userQuotaService.apply(apiReqDto);
    }

}
