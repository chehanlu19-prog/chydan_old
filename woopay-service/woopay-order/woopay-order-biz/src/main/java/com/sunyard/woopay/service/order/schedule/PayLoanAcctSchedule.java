package com.sunyard.woopay.service.order.schedule;

import com.sunyard.woopay.common.core.constant.enums.FunderPayStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.OrderStatusEnum;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.order.manager.ExecutePayLoanAcct;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/12/19
 */
@Slf4j
@Service
@AllArgsConstructor
public class PayLoanAcctSchedule {

	private final OrderLogPayService orderLogPayService;

	@Autowired
	private ExecutePayLoanAcct executePayLoanAcct;

	/**
	 * 放款成功记账服务
	 * @return
	 */
	@XxlJob("payLoanAcctHandler")
	public void payLoanAcct() {
		log.info("放款成功记账服务开始！");
		//查询支付流水表 条件：资方垫资状态为已垫资，查询日期为3天内的订单
		List<OrderLogPay> orderList = orderLogPayService.queryByOrderStatus(OrderStatusEnum.PAY_SUCCESS.getCode(), FunderPayStatusEnum.FUNDER_PAY_SUCCESS.getCode(),"" , "");
		if(orderList.isEmpty()){
			log.info("未查询到订单列表！");
			return;
		}
		//执行记账事务
		for(OrderLogPay orderLogPay :orderList){
			try {
				//执行记账事务
				executePayLoanAcct.executeLoanPayAcct(orderLogPay);
			}catch (Exception e){
				log.info("当前订单号【{}】放款记账失败",orderLogPay.getOrderId(),e);
			}
		}
		log.info("放款成功记账服务结束！");
	}
}
