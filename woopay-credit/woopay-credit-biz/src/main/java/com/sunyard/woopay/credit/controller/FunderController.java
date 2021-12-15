package com.sunyard.woopay.credit.controller;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.credit.dto.req.CustRepaymentNotifyReqDto;
import com.sunyard.woopay.credit.dto.req.CustomerInCome;
import com.sunyard.woopay.credit.dto.req.MerchantIncomeReqDto;
import com.sunyard.woopay.credit.manager.FunderManager;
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
 * @description:资方
 * @author: ali.lv
 * @create: 2021/12/9 9:22 上午
 **/
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/funder" )
@Api(value = "funder", tags = "资方")
public class FunderController {

	@Autowired
	private FunderManager funderManager;

	/**
	 * 商户进件
	 */
	@Inner(value = false)
	@ApiOperation(value = "商户进件", notes = "商户进件")
	@PostMapping(value = "/merchant/incoming/apply")
	public R merchantIncome(@RequestBody MerchantIncomeReqDto req) {
		log.info("用户进件请求参数:{}", JSON.toJSON(req));
		return R.ok(funderManager.merchantIncome(req));
	}

	/**
	 * 客户进件
	 */
	@Inner(value = false)
	@ApiOperation(value = "客户进件", notes = "客户进件")
	@PostMapping(value = "/customer/incoming/apply")
	public R customerIncome(@RequestBody CustomerInCome req) {
		log.info("用户进件请求参数:{}", JSON.toJSON(req));
		return R.ok(funderManager.customerIncome(req));
	}


	/**
	 * 客户还款
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "客户还款", notes = "客户还款")
	@PostMapping(value = "/customer/repayment/notify")
	public R custRepaymentNotify(@RequestBody CustRepaymentNotifyReqDto req) {
		log.info("客户还款通知请求参数:{}", JSON.toJSON(req));
		return R.ok(funderManager.custRepaymentNotify(req));
	}
}
