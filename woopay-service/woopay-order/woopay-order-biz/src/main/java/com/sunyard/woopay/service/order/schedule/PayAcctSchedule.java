package com.sunyard.woopay.service.order.schedule;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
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

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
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
		//List<OrderLogPay> orderList = orderLogPayService.queryByOrderStatus(OrderStatusEnum.PAY_SUCCESS.getCode(),"","" , ChargeOffStatusEnum.WAIT_ACCT.getCode());
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.in("order_status",OrderStatusEnum.PAY_SUCCESS.getCode(),OrderStatusEnum.REFUNDING.getCode());
		queryWrapper.eq("charge_off_status",ChargeOffStatusEnum.WAIT_ACCT.getCode());
		queryWrapper.le("DATE_FORMAT(CREATED_TIME,'%Y%m%d')", LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		queryWrapper.ge("DATE_FORMAT(CREATED_TIME,'%Y%m%d')",LocalDateTime.now().minus( 5, ChronoUnit.DAYS ).format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		List<OrderLogPay> orderList = orderLogPayService.list(queryWrapper);
		if(orderList.isEmpty()){
			log.info("未查询到可记账的订单列表！");
			return;
		}
		for(OrderLogPay orderLogPay :orderList){
			try {
				log.info("订单号：【{}】开始记账",orderLogPay.getOrderId());
				//执行记账事务
				executePayAcct.executePayAcct(orderLogPay);
			}catch (Exception e){
				log.error("当前订单号【{}】记账失败",orderLogPay.getOrderId(),e);
			}
		}
		log.info("支付记账服务结束！");
	}

}
