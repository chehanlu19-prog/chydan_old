package com.sunyard.woopay.service.merchant.manager.controller;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.account.dto.provide.trade.SeparateAccountProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.SeparateAccountQueryProvideReqDto;
import com.sunyard.woopay.service.merchant.manager.service.SeparateAccountService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/10 0010 13:59
 * @Description: 分账接口
 */
@Slf4j
@RestController
@RequestMapping("/separate")
@Api(value = "separate", tags = "账户资金分账")
public class SeparateAccountController {

	@Autowired
	private SeparateAccountService separateAccountService;

	/**
	 * 分账创建
	 * @param req
	 * @return
	 */
	@Inner(false)
	@PostMapping("/account/create")
	public ResponseDto create(@RequestBody SeparateAccountProvideReqDto req){
		log.info("请求数据：{}", JSONObject.toJSON(req));
		return separateAccountService.create(req);
	}

	/**
	 * 分账结果查询
	 * @param req
	 * @return
	 */
	@Inner(false)
	@PostMapping("/account/query")
	public ResponseDto query(@RequestBody SeparateAccountQueryProvideReqDto req){
		log.info("请求数据：{}", JSONObject.toJSON(req));
		return separateAccountService.query(req);
	}

}
