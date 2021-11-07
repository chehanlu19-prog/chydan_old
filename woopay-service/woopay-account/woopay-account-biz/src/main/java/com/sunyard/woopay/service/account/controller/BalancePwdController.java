package com.sunyard.woopay.service.account.controller;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.account.dto.issue.open.BalanceResetPwdIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.open.BalanceSmsCodeIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.open.BalanceUpdatePwdIssueReqDto;
import com.sunyard.woopay.service.account.manager.BalancePasswordManage;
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
 * @date 2021-03-20 19:57:58
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/balance")
@Api(value = "balance", tags = "电子账簿交易授权码管理")
public class BalancePwdController {

    @Autowired
    private BalancePasswordManage balancePasswordManage;

    /**
     * 交易授权码重置-验证码获取
     * @param balanceSmsCodeIssueReqDto
     * @return
     */
    @Inner(false)
    @ApiOperation(value = "交易授权码重置-验证码获取", notes = "交易授权码重置-验证码获取")
    @PostMapping("/resetPwd/smsCode")
    public ResponseDto resetPwdSmsCode(@RequestBody BalanceSmsCodeIssueReqDto balanceSmsCodeIssueReqDto){
        log.info("请求数据：{}", JSONObject.toJSON(balanceSmsCodeIssueReqDto));
        return balancePasswordManage.resetPwdSmsCode(balanceSmsCodeIssueReqDto);
    }

    /**
     * 交易授权码重置
     * @param balanceResetPwdIssueReqDto
     * @return
     */
    @Inner(false)
    @ApiOperation(value = "交易授权码重置", notes = "交易授权码重置")
    @PostMapping("/resetPassword")
    public ResponseDto resetPassword(@RequestBody BalanceResetPwdIssueReqDto balanceResetPwdIssueReqDto){
        log.info("请求数据：{}", JSONObject.toJSON(balanceResetPwdIssueReqDto));
        return balancePasswordManage.resetPassword(balanceResetPwdIssueReqDto);
    }

    /**
     * 交易授权码修改
     * @param balanceUpdatePwdIssueReqDto
     * @return
     */
    @Inner(false)
    @ApiOperation(value = "交易授权码修改", notes = "交易授权码修改")
    @PostMapping("/updatePassword")
    public ResponseDto updatePassword(@RequestBody BalanceUpdatePwdIssueReqDto balanceUpdatePwdIssueReqDto){
        log.info("请求数据：{}", JSONObject.toJSON(balanceUpdatePwdIssueReqDto));
        return balancePasswordManage.updatePassword(balanceUpdatePwdIssueReqDto);
    }
}
