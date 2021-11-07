package com.sunyard.woopay.service.merchant.manager.controller;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.BalanceResetPwdProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.BalanceSmsCodeProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.BalanceUpdatePwdProvideReqDto;
import com.sunyard.woopay.service.merchant.manager.service.BalancePasswordService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author hongfu
 * @version 1.0
 * @Description: 电子账簿
 */
@Slf4j
@RestController
public class BalancePasswordController {

    @Autowired
    private BalancePasswordService balancePasswordService;

	/**
	 * 交易授权码重置-验证码获取
	 * @param balanceSmsCodeProvideReqDto
	 * @return
	 */
	@Inner(false)
	@ApiOperation(value = "交易授权码重置-验证码获取", notes = "交易授权码重置-验证码获取")
	@PostMapping("/balance/resetPwd/smsCode")
	public ResponseDto resetPwdSmsCode(@RequestBody BalanceSmsCodeProvideReqDto balanceSmsCodeProvideReqDto){
		log.info("请求数据：{}", JSONObject.toJSON(balanceSmsCodeProvideReqDto));
		return balancePasswordService.resetPwdSmsCode(balanceSmsCodeProvideReqDto);
	}

	/**
	 * 交易授权码重置
	 * @param balanceResetPwdProvideReqDto
	 * @return
	 */
	@Inner(false)
	@ApiOperation(value = "交易授权码重置", notes = "交易授权码重置")
	@PostMapping("/balance/resetPassword")
	public ResponseDto resetPassword(@RequestBody BalanceResetPwdProvideReqDto balanceResetPwdProvideReqDto){
		log.info("请求数据：{}", JSONObject.toJSON(balanceResetPwdProvideReqDto));
		return balancePasswordService.resetPassword(balanceResetPwdProvideReqDto);
	}

	/**
	 * 交易授权码修改
	 * @param balanceUpdatePwdProvideReqDto
	 * @return
	 */
	@Inner(false)
	@ApiOperation(value = "交易授权码修改", notes = "交易授权码修改")
	@PostMapping("/balance/updatePassword")
	public ResponseDto updatePassword(@RequestBody BalanceUpdatePwdProvideReqDto balanceUpdatePwdProvideReqDto){
		log.info("请求数据：{}", JSONObject.toJSON(balanceUpdatePwdProvideReqDto));
		return balancePasswordService.updatePassword(balanceUpdatePwdProvideReqDto);
	}
}


