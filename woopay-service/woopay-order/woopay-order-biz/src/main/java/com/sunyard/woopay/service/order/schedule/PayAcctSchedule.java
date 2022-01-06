package com.sunyard.woopay.service.order.schedule;

import com.sunyard.woopay.common.core.constant.enums.ChargeOffStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.OrderStatusEnum;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.order.manager.ExecutePayAcct;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description:支付记账服务
 * @Auther: li.xiang
 * @create: 2021/12/18
 */

@Slf4j
@Service
@AllArgsConstructor
public class PayAcctSchedule {
	@Autowired
	private ExecutePayAcct executePayAcct;

	private final OrderLogPayService orderLogPayService;
	/**
	 * 支付记账服务
	 * @return
	 */
	@XxlJob("invokePayAcctHandler")
	public void invokePayAcct() {
		log.info("支付记账服务开始！");
		//查询支付流水表 条件：订单状态为成功，查询日期为3天内的订单
		List<OrderLogPay> orderList = orderLogPayService.queryByOrderStatus(OrderStatusEnum.PAY_SUCCESS.getCode(),"","" , ChargeOffStatusEnum.WAIT_ACCT.getCode());
		if(orderList.isEmpty()){
			log.info("未查询到可记账的订单列表！");
			return;
		}
		for(OrderLogPay orderLogPay :orderList){
			try {
				//执行记账事务
				executePayAcct.executePayAcct(orderLogPay);
			}catch (Exception e){
				log.info("当前订单号【{}】记账失败",orderLogPay.getOrderId(),e);
			}
		}
		log.info("支付记账服务结束！");
	}

}
