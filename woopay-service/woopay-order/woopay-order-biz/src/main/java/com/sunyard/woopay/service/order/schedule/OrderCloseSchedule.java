package com.sunyard.woopay.service.order.schedule;

import com.sunyard.woopay.common.core.constant.enums.OrderStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.QuotaUpdateEnum;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.order.manager.ExecutePayLoanAcct;
import com.sunyard.woopay.service.order.manager.PayNotifyManager;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description:订单关闭服务
 * @Auther: guangw.dang
 * @create: 2021/12/19
 */
@Slf4j
@Service
@AllArgsConstructor
public class OrderCloseSchedule {

	private final OrderLogPayService orderLogPayService;

	@Autowired
	private ExecutePayLoanAcct executePayLoanAcct;

	@Autowired
	private PayNotifyManager payNotifyManager;

	/**
	 * 订单关闭服务
	 * @return
	 */
	@XxlJob("orderCloseHandler")
	public void orderClose() {
		log.info("订单关闭服务开始！");
		//查询支付流水表 条件：资方垫资状态为已垫资，查询日期为3天内的订单
		List<OrderLogPay> orderList = orderLogPayService.queryByQuotaStatus(OrderStatusEnum.WAIT_PAY.getCode(), QuotaUpdateEnum.FREEZE.getCode());
		if(orderList.isEmpty()){
			log.info("未查询到订单列表！");
			return;
		}
		//执行订单关闭事务
		for(OrderLogPay orderLogPay :orderList){
			try {
				//执行订单关闭事务
				payNotifyManager.creditQuotaChange(orderLogPay);
			}catch (Exception e){
				log.info("当前订单号【{}】关闭失败",orderLogPay.getOrderId(),e);
			}
		}
		log.info("订单关闭服务结束！");
	}
}
