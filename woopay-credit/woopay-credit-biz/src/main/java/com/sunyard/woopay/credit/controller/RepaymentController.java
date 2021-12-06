package com.sunyard.woopay.credit.controller;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.credit.dto.req.*;
import com.sunyard.woopay.credit.dto.resp.PaymentPlanRespDto;
import com.sunyard.woopay.credit.manager.RepaymentPlanManage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @description:还款计划类
 * @author: ali.lv
 * @create: 2021/11/22 11:21 上午
 **/
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/credit" )
@Api(value = "repayment", tags = "还款管理")
public class RepaymentController {
	@Autowired
	private RepaymentPlanManage repaymentManage;

	/**
	 * 借据还款计划查询（外部）
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "借据还款计划查询", notes = "借据还款计划查询")
	@PostMapping(value = "/repayment/plan/query")
	public ApiRespDto<RepaymentPlanReqDto> repaymentPlanQuery (@RequestBody  ApiReqDto<RepaymentPlanReqDto> req) {
		log.info("借据还款计划查询请求参数:{}", JSON.toJSON(req));
		return ApiRespDto.ok(repaymentManage.repaymentPlanQuery(req.getContent()));
	}

	/**
	 * 借据还款计划查询（内部）
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "借据还款计划查询", notes = "借据还款计划查询")
	@PostMapping(value = "/repayment/plan/query/inner")
	public ResponseDto repaymentPlanQueryInner (@RequestBody RepaymentPlanReqDto req) {
		log.info("借据还款计划查询请求参数:{}", JSON.toJSON(req));
		return repaymentManage.repaymentPlanQuery(req);
	}

	/**
	 * 生成借据还款计划
	 */
	@Inner(value = false)
	@ApiOperation(value = "生成借据还款计划", notes = "生成借据还款计划")
	@PostMapping(value = "/plan/create")
	public R repaymentPlanCreate(@RequestBody CreatePaymentPlanReqDto req) {
		log.info("生成借据还款计划请求参数:{}", JSON.toJSON(req));
		return R.ok(repaymentManage.repaymentPlanCreate(req));
	}

	/**
	 * 更新借据还款计划
	 */
	@Inner(value = false)
	@ApiOperation(value = "更新借据还款计划", notes = "更新借据还款计划")
	@PostMapping(value = "/plan/update")
	public R repaymentPlanUpdate(@RequestBody UpdatePaymentPlanReqDto req) {
		log.info("更新借据还款计划请求参数:{}", JSON.toJSON(req));
		return R.ok(repaymentManage.repaymentPlanUpdate(req));
	}

	/**
	 * 发起放款
	 */
	@Inner(value = false)
	@ApiOperation(value = "发起放款", notes = "发起放款")
	@PostMapping(value = "/make/loan")
	public R makeLoan(@RequestBody MakeLoanReqDto req) {
		log.info("发起放款请求参数:{}", JSON.toJSON(req));
		return R.ok(repaymentManage.makeLoan(req));
	}

	/**
	 * 轮询借据状态
	 */
	@Inner(value = false)
	@ApiOperation(value = "轮询借据状态", notes = "轮询借据状态")
	@PostMapping(value = "/polling/iou/status")
	public R pollingIouStatus() {
		log.info("轮询借据状态");
		return R.ok(repaymentManage.pollingIouStatus());
	}

	/**
	 * 向资方推送放款结果
	 */
	@Inner(value = false)
	@ApiOperation(value = "向资方推送放款结果", notes = "向资方推送放款结果")
	@PostMapping(value = "/loanresult/funder/notice")
	public R noticeLoanResultToFunder(@RequestBody NoticeLoanResultToFunderReqDto req) {
		log.info("发起放款请求参数:{}", JSON.toJSON(req));
		return R.ok(repaymentManage.noticeLoanResultToFunder(req));
	}

	/**
	 * 根据还款计划编号查询还款计划
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "根据还款计划编号查询还款计划", notes = "根据还款计划编号查询还款计划")
	@PostMapping(value = "/repayment/query/repayPlanId")
	public R queryRepaymentById(@RequestParam("repayPlanId") String repayPlanId) {
		return repaymentManage.queryRepaymentById(repayPlanId);
	}
}
