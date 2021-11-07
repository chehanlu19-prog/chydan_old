package com.sunyard.woopay.service.merchant.manager.controller;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.account.dto.provide.trade.*;
import com.sunyard.woopay.service.merchant.manager.service.GuaranteeConfirmService;
import com.sunyard.woopay.service.merchant.manager.service.GuaranteeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/7 0007 13:54
 * @Description: 担保类接口
 */
@Slf4j
@RestController
public class GuaranteeController {

	@Autowired
	private GuaranteeService guaranteeService;

	@Autowired
	private GuaranteeConfirmService guaranteeConfirmService;

	/**
	 * 合并支付担保下单
	 * @param req
	 * @return
	 */
	@Inner(false)
	@PostMapping("/guarantee/combined/create")
	public ResponseDto combinedCreate(@RequestBody CombinedGuaranteeDepositProvideReqDto req){
		log.info("请求数据：{}", JSONObject.toJSON(req));
		return guaranteeService.combinedCreate(req);
	}

	/**
	 * 合并支付担保下单查询
	 * @param req
	 * @return
	 */
	@Inner(false)
	@PostMapping("/guarantee/combined/query")
	public ResponseDto combinedQuery(@RequestBody CombinedGuaranteeQueryProvideReqDto req){
		log.info("请求数据：{}", JSONObject.toJSON(req));
		ResponseDto responseDto = guaranteeService.combinedQuery(req);
		log.info("响应数据：{}", JSONObject.toJSON(responseDto));

		return responseDto;
	}

	/**
	 * 担保确认
	 * @param req
	 * @return
	 */
	@Inner(false)
	@PostMapping("/guarantee/confirm")
	public ResponseDto confirm(@RequestBody GuaranteeConfirmProvideReqDto req){
		log.info("请求数据：{}", JSONObject.toJSON(req));
		return guaranteeConfirmService.guaranteeConfirm(req);
	}

	/**
	 * 合并支付担保确认
	 * @param req
	 * @return
	 */
	@Inner(false)
	@PostMapping("/guarantee/combined/confirm")
	public ResponseDto combinedConfirm(@RequestBody CombinedDepositsConfirmProvideReqDto req){
		log.info("请求数据：{}", JSONObject.toJSON(req));
		return guaranteeConfirmService.combinedGuaranteeConfirm(req);
	}

	/**
	 * 合并支付担保确认结果查询
	 * @param req
	 * @return
	 */
	@Inner(false)
	@PostMapping("/guarantee/combined/confirmQuery")
	public ResponseDto combinedConfirmQuery(@RequestBody CombinedDepositsConfirmQueryProvideReqDto req){
		log.info("请求数据：{}", JSONObject.toJSON(req));
		return guaranteeConfirmService.combinedGuaranteeConfirmQuery(req);
	}

}
