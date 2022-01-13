package com.sunyard.woopay.service.order.schedule;

import com.sunyard.woopay.common.core.constant.enums.ChargeOffStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.OrderStatusEnum;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.order.manager.ExecutePayAcct;
import com.sunyard.woopay.service.order.manager.ExecuteRepayAcct;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @ClassName: RepayAcctSchedule
 * @Deescription: 还款记账服务
 * @Author: guangw.dang
 * @Date: 2022/1/11 22:26
 * @Version: V1.0
 **/
@Slf4j
@Service
@AllArgsConstructor
public class RepayAcctSchedule {

	@Autowired
	private ExecutePayAcct executePayAcct;

	@Autowired
	private ExecuteRepayAcct executeRepayAcct;

	private final OrderLogPayService orderLogPayService;

	/**
	 * 还款记账服务
	 * @return
	 */
	@XxlJob("invokeRepayAcctHandler")
	public void invokeRepayAcct() {
		log.info("支付记账服务开始！");
		//查询还款流水表 条件：订单状态为成功，并且未落账，查询日期为3天内的订单
		List<OrderLogPay> orderList = orderLogPayService.queryRepayByOrderStatus(OrderStatusEnum.PAY_SUCCESS.getCode(), ChargeOffStatusEnum.WAIT_ACCT.getCode());
		if(orderList.isEmpty()){
			log.info("未查询到可记账的订单列表！");
			return;
		}
		for(OrderLogPay orderLogPay :orderList){
			try {
				//遍历子订单
				if(!orderLogPay.getOrderId().equals(orderLogPay.getPrntOrderId())) {
					//执行记账事务
					executeRepayAcct.executeRefundAcct(orderLogPay);
				}
			}catch (Exception e){
				log.info("当前订单号【{}】记账失败",orderLogPay.getOrderId(),e);
			}
		}
		log.info("还款记账服务结束！");
	}
}
