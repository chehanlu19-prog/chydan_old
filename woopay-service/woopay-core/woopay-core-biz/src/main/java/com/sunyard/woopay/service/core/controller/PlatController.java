package com.sunyard.woopay.service.core.controller;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.service.core.dto.req.*;
import com.sunyard.woopay.service.core.manager.*;
import com.sunyard.woopay.service.core.service.AcctInfoMainService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * @author ：hwx
 * @date ：Created in 2022/5/20 15:36
 * @description：
 * @modified By：
 * @version: 1.0
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/core/platform")
@Api(value = "outCommon", tags = "提供平台管理端接口")
public class PlatController {

	@Autowired
	private SmsCodeManager smsSendManager;

	@Autowired
	private PayerWithPayeeManager payerWithPayeeManager;

	@Autowired
	private AcctWithdrawManager acctWithdrawManager;

	@Autowired
	private AcctRechargeManager acctRechargeManager;

	@Autowired
	private PlatAcctTransManager platAcctTransManager;

	@Autowired
	private AcctInfoMainService acctInfoMainService;

	/**
	 * 发送短信验证码
	 *
	 * @param withdrawalSmsReqDto
	 * @return
	 */
//	@Inner(value = false)
	@ApiOperation(value = "发送短信验证码", notes = "发送短信验证码")
	@PostMapping("/smsCode/send")
	public NewApiRespDto sendCodeSms(@RequestBody WithdrawalSmsReqDto withdrawalSmsReqDto) {
		log.info("发送短信验证码接口入参:{}",withdrawalSmsReqDto);
		return smsSendManager.phoneSmsCode(withdrawalSmsReqDto);
	}

	/**
	 * 提现,获取收款方和付款方信息
	 *
	 * @param dto
	 * @return
	 */
	@ApiOperation(value = "提现,获取收款方和付款方信息", notes = "提现,获取收款方和付款方信息")
	@PostMapping("/getBookNoAndBankList")
	public NewApiRespDto getPayerWithPayee(@RequestBody PayeeAndPayerReqDto dto) {
		log.info("查询收款方和付款方信息,入参信息:{}", dto);
		return payerWithPayeeManager.getPayee(dto);

	}

	/**
	 * 管理控制台提现_平台/资方/商户
	 *
	 * @param reqDto
	 * @return
	 */
	@ApiOperation(value = "管理控制台提现_平台", notes = "管理控制台提现_平台")
	@PostMapping(value = "/withdraw")
//	@PreAuthorize("@pms.hasPermission('plat_withdraw)" )
	public NewApiRespDto platWithdraw(@RequestBody WithdrawReqDto reqDto) {
		log.info("控制台提现请求参数:{}", JSON.toJSON(reqDto));
		return acctWithdrawManager.withdraw(reqDto);
	}

	/**
	 * 管理控制台_平台账簿划转
	 *
	 * @param reqDto
	 * @return
	 */
	@ApiOperation(value = "管理控制台_平台账簿划转", notes = "管理控制台_平台账簿划转")
	@PostMapping(value = "/trans")
	public NewApiRespDto platAcctTrans(@RequestBody PlatAcctTransReqDto reqDto) {
		log.info("平台账簿划转请求参数:{}", JSON.toJSON(reqDto));
		return platAcctTransManager.platAcctTrans(reqDto);
	}

	@ApiOperation(value = "管理控制台充值(新)", notes = "管理控制台充值(新)")
	@PostMapping(value = "/recharge")
//	@PreAuthorize("@pms.hasPermission('plat_withdraw)" )
	public NewApiRespDto platAcctRecharge(@RequestBody AcctRechargeReqContent reqDto) {
		log.info("管理控制台充值入参(新):{}", JSON.toJSON(reqDto));
		return (acctRechargeManager.recharge(reqDto));
	}

	/**
	 * 获取账户账簿信息
	 *
	 * @return
	 */
	@ApiOperation(value = "获取账户账簿信息", notes = "获取账户账簿信息")
	@GetMapping("/getDetail")
	public NewApiRespDto queryPlatAcct() {
		return acctInfoMainService.getDetailAcct();
	}
}
