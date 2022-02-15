package com.sunyard.woopay.service.order.controller;

import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.order.manager.AdjustReturnManage;
import com.sunyard.woopay.service.order.manager.RefundManage;
import com.sunyard.woopay.service.order.schedule.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description:测试定时任务相关的controller
 * @Auther: li.xiang
 * @create: 2021/12/7
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/ord1")
@Api(value = "ord1", tags = " 测试")
public class ScheduleController {

	@Autowired
	private PaySplitSchedule paySplitSchedule;

	@Autowired
	private QuerySchedule querySchedule;

	@Autowired
	private PayLoanSchedule payLoanSchedule;

	@Autowired
	private RefundManage refundManage;

	@Autowired
	private PayAcctSchedule payAcctSchedule;

	@Autowired
	private RefundSchedule refundSchedule;

	@Autowired
	private RefundSplitSchedule refundSplitSchedule;

	@Autowired
	private RefundSplitAcctSch refundSplitAcctSch;

	@Autowired
	private OrderCloseSchedule orderCloseSchedule;

	@Autowired
	private RefundAcctSchedule refundAcctSchedule;

	@Autowired
	private AdjustReturnManage adjustReturnManage;
	/**
	 * 支付记账
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "支付记账", notes = "支付记账")
	@PostMapping( value = "/pay/acct" )
	public void payAcct() {
		log.info("支付分账");
		payAcctSchedule.invokePayAcct();
	}

	/**
	 * 支付分账
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "支付分账", notes = "支付分账")
	@PostMapping( value = "/pay/split" )
	public void splitAcct() {
		log.info("支付分账");
		paySplitSchedule.splitAcctSchedule();
	}

	/**
	 * 支付结果查询
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "支付结果查询", notes = "支付结果查询")
	@PostMapping( value = "/pay/result/query" )
	public void payResultQuery() {
		log.info("支付结果查询");
		querySchedule.payResultQuery();
	}
	/**
	 * 退款结果查询
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "退款结果查询", notes = "退款结果查询")
	@PostMapping( value = "/pay/result/refund" )
	public void refundResultQuery() {
		log.info("支付结果查询");
		querySchedule.refundResultQuery();
	}


	/**
	 * 放款
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "放款", notes = "放款")
	@PostMapping( value = "/pay/loan" )
	public void invokeLoan() {
		log.info("放款");
		payLoanSchedule.invokeLoan();
	}


	/**
	 * 执行退款
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "执行退款", notes = "执行退款")
	@PostMapping( value = "/execute/refund" )
	public void executeRefund() {
		log.info("执行退款");
		refundSchedule.refundSchedule();
	}

	/**
	 * 执行退款分账
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "执行退款分账", notes = "执行退款分账")
	@PostMapping( value = "/execute/refund/split" )
	public void executeRefundSplit() {
		log.info("执行退款分账");
		refundSplitSchedule.refundSplitSchedule();
	}

	/**
	 * 执行退款分账记账
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "执行退款分账记账", notes = "执行退款分账记账")
	@PostMapping( value = "/refund/split/acct" )
	public void refundrSplitAcctSch() {
		log.info("执行退款分账");
		refundSplitAcctSch.refundSplitAcctSch();
	}

	/**
	 * 订单关闭
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "订单关闭", notes = "订单关闭")
	@PostMapping( value = "/ord1/close" )
	public void orderClose() {
		log.info("订单关闭");
		orderCloseSchedule.orderClose();
	}

	/**
	 * 退款记账
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "退款记账", notes = "退款记账")
	@PostMapping( value = "/refund/acct" )
	public void invokeRefundAcct() {
		log.info("退款记账");
		refundAcctSchedule.invokeRefundAcct();
	}
	/**
	 * 通知营销
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "通知营销", notes = "通知营销")
	@PostMapping( value = "/notify/mkt" )
	public void notifyMkt(String orderId,String adjustAcctStatus) {
		log.info("通知营销");
		adjustReturnManage.notifyMkt(orderId,adjustAcctStatus);
	}


}
