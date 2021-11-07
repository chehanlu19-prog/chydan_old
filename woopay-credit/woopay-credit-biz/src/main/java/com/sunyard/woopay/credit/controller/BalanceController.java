package com.sunyard.woopay.credit.controller;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.security.annotation.ApiSign;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.security.annotation.ParamVerify;
import com.sunyard.woopay.credit.dto.ResetBalancePwdReqDto;
import com.sunyard.woopay.credit.dto.ResetPwdSmsCodeReqDto;
import com.sunyard.woopay.credit.dto.UpdateBalancePwdReqDto;
import com.sunyard.woopay.credit.manager.BalancePwdManager;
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
 * 电子账簿交易授权码管理
 * @author daoq.c
 * @date 2021-03-18 20:21:53
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/balance")
@Api(value = "balance", tags = " 电子账簿交易授权码管理")
public class BalanceController {

    @Autowired
    private BalancePwdManager balancePwdManager;

    /**
     * 交易授权码重置-获取短信验证码
     * @param req
     * @return
     */
    @ApiSign
    @ParamVerify
    @Inner(value = false)
    @ApiOperation(value = "交易授权码重置-获取短信验证码", notes = "交易授权码重置-获取短信验证码")
    @PostMapping( value = "/resetPwd/smsCode" )
    public ApiRespDto resetPwdSmsCode(@RequestBody ApiReqDto<ResetPwdSmsCodeReqDto> req) {
        log.info("交易授权码重置-获取短信验证码，请求参数:{}", JSON.toJSON(req));
        return ApiRespDto.ok(balancePwdManager.resetPwdSmsCode(req.getBizContent()));
    }

    /**
     * 电子账簿交易授权码重置
     * @param req
     * @return
     */
    @ApiSign
    @ParamVerify
    @Inner(value = false)
    @ApiOperation(value = "电子账簿交易授权码重置", notes = "电子账簿交易授权码重置")
    @PostMapping( value = "/resetPassword" )
    public ApiRespDto resetPassword(@RequestBody ApiReqDto<ResetBalancePwdReqDto> req) {
        log.info("电子账簿交易授权码重置，请求参数:{}", JSON.toJSON(req));
        return ApiRespDto.ok(balancePwdManager.resetPassword(req.getBizContent()));
    }

    /**
     * 电子账簿交易授权码修改
     * @param req
     * @return
     */
    @ApiSign
    @ParamVerify
    @Inner(value = false)
    @ApiOperation(value = "电子账簿交易授权码修改", notes = "电子账簿交易授权码修改")
    @PostMapping( value = "/updatePassword" )
    public ApiRespDto updatePassword(@RequestBody ApiReqDto<UpdateBalancePwdReqDto> req) {
        log.info("电子账簿交易授权码修改，请求参数:{}", JSON.toJSON(req));
        return ApiRespDto.ok(balancePwdManager.updatePassword(req.getBizContent()));
    }
}
