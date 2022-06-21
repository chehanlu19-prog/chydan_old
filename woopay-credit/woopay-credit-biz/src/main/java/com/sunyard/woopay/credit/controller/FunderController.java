package com.sunyard.woopay.credit.controller;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.sign.annotation.ApiSign;
import com.sunyard.woopay.credit.dto.req.DepositCancelNotifyReqDto;
import com.sunyard.woopay.credit.dto.req.DepositNotifyReqDto;
import com.sunyard.woopay.credit.dto.req.MerchantIncome;
import com.sunyard.woopay.credit.dto.resp.ResultRespDto;
import com.sunyard.woopay.credit.manager.DepositChangeNotifyManager;
import com.sunyard.woopay.credit.manager.FunderManager;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description:资方
 * @author: ali.lv
 * @create: 2021/12/9 9:22 上午
 **/
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/funder")
@Api(value = "funder", tags = "资方")
public class FunderController {

	@Autowired
	private FunderManager funderManager;

	@Autowired
	private DepositChangeNotifyManager depositChangeNotifyManager;

	/**
	 * 商户进件
	 */
	@Inner(value = false)
	@ApiOperation(value = "商户进件", notes = "商户进件")
	@PostMapping(value = "/merchant/incoming/apply")
	public R merchantIncome(@RequestBody MerchantIncome req) {
		log.info("用户进件请求参数:{}", JSON.toJSON(req));
		return funderManager.merchantIncome(req);
	}

	/**
	 * 资方保证金通知
	 */
	@Inner(value = false)
	@ApiOperation(value = "资方保证金通知", notes = "资方保证金通知")
	@PostMapping(value = "/deposit/notify/inner")
	public R<ResultRespDto> depositChangeNotify(@RequestBody ApiReqDto<DepositNotifyReqDto> reqDto) {
		log.info("资方保证金通知请求参数:{}", JSON.toJSON(reqDto));
		return depositChangeNotifyManager.funderNotifyDepositChng(reqDto);
	}

	@Inner(value = false)
	@ApiOperation(value = "资金方取消收买通知", notes = "资金方取消收买通知")
	@PostMapping(value = "/deposit/cancel/notify/inner")
	public R<ResultRespDto> depositCancelNotify(@RequestBody ApiReqDto<DepositCancelNotifyReqDto> reqDto) {

		log.info("资金方取消收买通知,入参:{}",reqDto);
		return depositChangeNotifyManager.depositCancelLoan(reqDto);
	}
}
