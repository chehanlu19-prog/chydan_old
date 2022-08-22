package com.sunyard.woopay.service.core.controller;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.util.Rresult;

import com.sunyard.woopay.service.core.dto.req.AcctRechargeReqContent;
import com.sunyard.woopay.service.core.dto.req.PayeeAndPayerReqDto;
import com.sunyard.woopay.service.core.dto.req.PlatWithdrawReqDto;
import com.sunyard.woopay.service.core.dto.req.WithdrawalSmsReqDto;
import com.sunyard.woopay.service.core.manager.NewAcctRechargeManager;
import com.sunyard.woopay.service.core.manager.PayerWithPayeeManager;
import com.sunyard.woopay.service.core.manager.PlatWithdrawManager;
import com.sunyard.woopay.service.core.manager.SmsCodeManager;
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
 * @author ：hwx
 * @date ：Created in 2022/5/20 15:36
 * @description：
 * @modified By：
 * @version: 1.0
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/outCommon")
@Api(value = "outCommon", tags = "提供外部/管理端接口")
public class OutController {

	@Autowired
	private SmsCodeManager smsSendManager;

	@Autowired
	private PayerWithPayeeManager payerWithPayeeManager;

	@Autowired
	private PlatWithdrawManager platWithdrawManager;

	@Autowired
	private NewAcctRechargeManager newAcctRechargeManager;

	/**
	 * 发送短信验证码
	 *
	 * @param withdrawalSmsReqDto
	 * @return
	 */
//	@Inner(value = false)
	@ApiOperation(value = "发送短信验证码", notes = "发送短信验证码")
	@PostMapping("/smsCode/send")
	public Rresult sendCodeSms(@RequestBody WithdrawalSmsReqDto withdrawalSmsReqDto) {
		log.info("发送短信验证码接口入参:{}",withdrawalSmsReqDto);
		return smsSendManager.phoneSmsCode(withdrawalSmsReqDto);
	}

	/**
	 * 平台提现,获取收款方和付款方信息
	 *
	 * @param dto
	 * @return
	 */
	@ApiOperation(value = "平台提现,获取收款方和付款方信息", notes = "平台提现,获取收款方和付款方信息")
	@PostMapping("/getBookNoAndBankList")
	public Rresult getPayerWithPayee(@RequestBody PayeeAndPayerReqDto dto) {
		log.info("查询收款方和付款方信息,入参信息:{}", dto);
		return payerWithPayeeManager.getPayee(dto);

	}

	/**
	 * 管理控制台提现_平台
	 *
	 * @param reqDto
	 * @return
	 */
	@ApiOperation(value = "管理控制台提现_平台", notes = "管理控制台提现_平台")
	@PostMapping(value = "/platform/withdraw")
	public Rresult platWithdrawInner(@RequestBody PlatWithdrawReqDto reqDto) {
		log.info("控制台提现请求参数:{}", JSON.toJSON(reqDto));
		return platWithdrawManager.platWithdraw(reqDto);
	}

	/**
	 * 管理控制台_平台账簿划转
	 *
	 * @param reqDto
	 * @return
	 */
//	@ApiOperation(value = "管理控制台_平台账簿划转", notes = "管理控制台_平台账簿划转")
//	@PostMapping(value = "/platform/trans")
//	public Rresult platAcctTrans(@RequestBody PlatAcctTransReqDto reqDto) {
//		log.info("平台账簿划转请求参数:{}", JSON.toJSON(reqDto));
//		return platAcctTransManager.platAcctTrans(reqDto);
//	}

	@ApiOperation(value = "管理控制台充值(新)", notes = "管理控制台充值(新)")
	@PostMapping(value = "/acct/recharge")
	public Rresult platAcctRecharge(@RequestBody AcctRechargeReqContent reqDto) {
		log.info("管理控制台充值入参(新):{}", JSON.toJSON(reqDto));
		return (newAcctRechargeManager.service(reqDto));
	}
}
