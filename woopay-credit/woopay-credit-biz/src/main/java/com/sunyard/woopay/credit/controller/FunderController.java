package com.sunyard.woopay.credit.controller;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.credit.dto.req.*;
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
	 * 客户借款申请
	 */
	@Inner(value = false)
	@ApiOperation(value = "客户借款申请", notes = "客户借款申请")
	@PostMapping(value = "/customer/borrow/apply")
	public R makeLoan(@RequestBody CustBorrowApplyReqDto req) {
		log.info("发起放款请求参数:{}", JSON.toJSON(req));
		return R.ok(funderManager.makeLoan(req));
	}

	/**
	 * 放款通知
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "放款通知", notes = "放款通知")
	@PostMapping(value = "/customer/loan/notify")
	public R loanNotify(@RequestBody CustLoanNotifyReqDto req) {
		log.info("放款通知请求参数:{}", JSON.toJSON(req));
		return R.ok(funderManager.loanNotify(req));
	}

	/**
	 * 退款通知
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "退款通知", notes = "退款通知")
	@PostMapping(value = "/refund/notify")
	public R refundNotify(@RequestBody RefundNotifyReqDto req) {
		log.info("退款通知请求参数:{}", JSON.toJSON(req));
		return R.ok(funderManager.refundNotify(req));
	}

	/**
	 * 客户退款申请
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "商户退款通知", notes = "商户退款通知")
	@PostMapping(value = "/customer/refund/apply")
	public R custRefundApply(@RequestBody CustRefundApplyReqDto req) {
		log.info("商户退款通知请求参数:{}", JSON.toJSON(req));
		return R.ok(funderManager.custRefundApply(req));
	}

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
