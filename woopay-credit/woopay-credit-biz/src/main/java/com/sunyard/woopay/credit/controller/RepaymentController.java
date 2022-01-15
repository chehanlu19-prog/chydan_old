package com.sunyard.woopay.credit.controller;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.credit.dto.req.RepaymentPlanCreateReqDto;
import com.sunyard.woopay.credit.dto.req.RepaymentPlanReqDto;
import com.sunyard.woopay.credit.manager.NotifyManager;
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
	@Autowired
	private NotifyManager notifyManager;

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
	 * 更新借据还款计划
	 */
//	@Inner(value = false)
//	@ApiOperation(value = "更新借据还款计划", notes = "更新借据还款计划")
//	@PostMapping(value = "/plan/update")
//	public R repaymentPlanUpdate(@RequestBody UpdatePaymentPlanReqDto req) {
//		log.info("更新借据还款计划请求参数:{}", JSON.toJSON(req));
//		return notifyManager.repaymentPlanUpdate(req);
//	}

	/**
	 * 根据还款计划编号查询还款计划
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "根据还款计划编号查询还款计划", notes = "根据还款计划编号查询还款计划")
	@PostMapping(value = "/repayment/query/repayPlanId")
	public R queryRepaymentById(@RequestParam("repayPlanId") String repayPlanId) {
		log.info("根据还款计划编号查询还款计划:{}", repayPlanId);
		return repaymentManage.queryRepaymentById(repayPlanId);
	}

	/**
	 *生成借据及还款计划
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "生成借据及还款计划", notes = "生成借据及还款计划")
	@PostMapping(value = "/repayment/plan/create")
	public R planCreat(@RequestBody RepaymentPlanCreateReqDto req) {
		log.info("生成借据及还款计划:{}", JSON.toJSON(req));
		return repaymentManage.planCreat(req);
	}

	/**
	 *查询14天内的还款计划
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "查询14天内的还款计划", notes = "查询14天内的还款计划")
	@PostMapping(value = "/repayment/within/14days")
	public R repayPlanQueryWithin14Days() {
		log.info("查询14天内的还款计划");
		return repaymentManage.repayPlanQueryWithin14Days();
	}

	/**
	 * 无还款时退款更新还款计划及借据
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "无还款时退款更新还款计划及借据", notes = "无还款时退款更新还款计划及借据")
	@PostMapping(value = "/repayment/without/repay")
	public R UpdateRepayPlanWithoutRepay(@RequestParam("payOrderId") String payOrderId) {
		log.info("无还款时退款更新还款计划及借据:{}", payOrderId);
		return repaymentManage.UpdateRepayPlanWithoutRepay(payOrderId);
	}
}
