package com.sunyard.woopay.exchange.controller.task;

import com.sunyard.woopay.common.core.constant.enums.MajorEventEnum;
import com.sunyard.woopay.common.log.annotation.EventLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.exchange.schedule.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author wd
 * @program: woopay
 * @description: 补偿任务接口
 * @date 2021-06-25 14:50:43
 * @Version 1.0
 */
@RequestMapping(value = "/payCore/")
@RestController
public class TaskApiController {

	@Autowired
	private OrderStatusSchedule orderStatusSchedule;

	@Autowired
	private PayResultNotifySechedule payResultNotifySechedule;

	@Autowired
	private RefundResultSechdule refundResultSechdule;

	@Autowired
	private TradeStatisticsSchedule tradeStatisticsSchedule;

	@Autowired
	private WithdrawalStatisticsSchedule withdrawalStatisticsSchedule;

	/**
	 * 订单状态更新任务(定时更新超时的订单)
	 *
	 * @return
	 */
	@Inner(value = false)
	@PostMapping( value = "dealOverTimeOrders" )
	public void dealOverTimeOrders() {
		orderStatusSchedule.dealOverTimeOrders();
	}

	/**
	 * 支付结果通知补偿任务
	 *
	 * @return
	 */
	@Inner(value = false)
	@PostMapping( value = "payResultTxnStautsFlush" )
	public void payResultTxnStautsFlush() {
		payResultNotifySechedule.payResultTxnStautsFlush();
	}

	/**
	 * 退款结果补偿任务
	 *
	 * @return
	 */
	@Inner(value = false)
	@PostMapping( value = "refundResultDeal" )
	public void refundResultDeal() {
		refundResultSechdule.refundResultDeal();
	}

	/**
	 * 交易统计任务
	 *
	 * @return
	 */
	@EventLog(value =  MajorEventEnum.TRADE_STATISTICS)
	@Inner(value = false)
	@PostMapping( value = "dealTradeStatistics" )
	public void dealTradeStatistics() {
		tradeStatisticsSchedule.dealTradeStatistics();
	}

	/**
	 * 二级商户提现统计
	 *
	 * @return
	 */
	@EventLog(value =  MajorEventEnum.WITHDRAWAL_STATISTICS)
	@Inner(value = false)
	@PostMapping( value = "withdrawalStatistics" )
	public void withdrawalStatistics() {
		withdrawalStatisticsSchedule.withdrawalStatistics();
	}

}
