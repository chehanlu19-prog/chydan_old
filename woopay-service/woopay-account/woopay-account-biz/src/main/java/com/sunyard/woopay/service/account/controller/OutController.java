//package com.sunyard.woopay.service.account.controller;
//
//import com.sunyard.woopay.common.core.util.Rresult;
//import com.sunyard.woopay.common.security.annotation.Inner;
//import com.sunyard.woopay.service.account.dto.req.PayeeAndPayerReqDto;
//import com.sunyard.woopay.service.account.dto.req.WithdrawalSmsReqDto;
//import com.sunyard.woopay.service.account.manager.PayerWithPayeeManager;
//import com.sunyard.woopay.service.account.manager.SmsCodeManager;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import lombok.AllArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
///**
// * @author ：hwx
// * @date ：Created in 2022/5/20 15:36
// * @description：
// * @modified By：
// * @version: 1.0
// */
//@Slf4j
//@RestController
//@AllArgsConstructor
//@RequestMapping("/outCommon")
//@Api(value = "outCommon", tags = "提供外部/管理端接口")
//public class OutController {
//
//	@Autowired
//	private SmsCodeManager smsSendManager;
//
//	@Autowired
//	private PayerWithPayeeManager payerWithPayeeManager;
//
//	/**
//	 * 发送短信验证码å
//	 *
//	 * @param withdrawalSmsReqDto
//	 * @return
//	 */
////	@Inner(value = false)
//	@ApiOperation(value = "发送短信验证码", notes = "发送短信验证码")
//	@PostMapping("/smsCode/send")
//	public Rresult sendCodeSms(@RequestBody WithdrawalSmsReqDto withdrawalSmsReqDto) {
//		log.info("发送短信验证码接口入参:{}",withdrawalSmsReqDto);
//		return smsSendManager.phoneSmsCode(withdrawalSmsReqDto);
//	}
//
//	/**
//	 * 平台提现,获取收款方和付款方信息
//	 *
//	 * @param dto
//	 * @return
//	 */
//	@ApiOperation(value = "平台提现,获取收款方和付款方信息", notes = "平台提现,获取收款方和付款方信息")
//	@PostMapping("/getBookNoAndBankList")
//	public Rresult getPayerWithPayee(@RequestBody PayeeAndPayerReqDto dto) {
//		log.info("查询收款方和付款方信息,入参信息:{}", dto);
//		return payerWithPayeeManager.getPayee(dto);
//
//	}
//}
