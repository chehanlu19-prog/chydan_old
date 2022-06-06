package com.sunyard.woopay.credit.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.credit.dto.req.*;
import com.sunyard.woopay.credit.manager.NotifyManager;
import com.sunyard.woopay.credit.manager.RepaymentPlanManage;
import com.sunyard.woopay.credit.schedule.CompensateSchedule;
import com.sunyard.woopay.credit.service.CrRepaymentPlanService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;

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

	@Autowired
	private CompensateSchedule compensateSchedule;

	@Autowired
	private CrRepaymentPlanService crRepaymentPlanService;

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
	 * 退款成功
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "退款成功", notes = "退款成功")
	@PostMapping(value = "/repayment/refund")
	public R refund(@RequestBody RefundReqDto reqDto) {
		log.info("退款成功:{}", reqDto);
		return repaymentManage.refund(reqDto);
	}

	/**
	 * 查询订单/还款计划是否提前还款
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "查询订单/还款计划是否提前还款", notes = "查询订单/还款计划是否提前还款")
	@PostMapping(value = "/repayment/early/repay")
	public R earlyRepay(@RequestBody EarlyRepayReqDto reqDto) {
		log.info("查询订单/还款计划是否提前还款入参:{}", reqDto);
		return repaymentManage.earlyRepay(reqDto);
	}

	/**
	 * 前端查询逾期明细
	 * @return
	 */
//	@Inner(value = false)
	@ApiOperation(value = "前端查询逾期明细", notes = "前端查询逾期明细")
	@GetMapping(value = "/repayment/overdueDetail/query")
	@PreAuthorize("@pms.hasPermission('overdueDetail_query_view')" )
	public Rresult overdueDetailQuery(Page page, OverdueDetailQueryReqDto reqDto) {
		log.info("前端查询逾期明细入参:{}", reqDto);
		return Rresult.ok(crRepaymentPlanService.overdueDetail(page,reqDto));
	}

	/**
	 * 前端逾期明细导出功能
	 * @return
	 */
//	@Inner(value = false)
	@ApiOperation(value = "前端逾期明细导出", notes = "前端逾期明细导出")
	@GetMapping(value = "/repayment/overdueDetail/export")
	@PreAuthorize("@pms.hasPermission('overdueDetail_query_export')" )
	public void overdueDetailExport(OverdueDetailExportReqDto reqDto, HttpServletResponse response) {
		log.info("前端逾期明细导出入参:{}", reqDto);
		repaymentManage.overdueDetailExport(reqDto,response);
	}

	@Inner(value = false)
	@PostMapping(value = "/test")
	public void test() {
		compensateSchedule.caclOverDueAmt();
	}

}
