package com.sunyard.woopay.exchange.schedule;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author wd
 * @program: woopay
 * @description: 订单状态更新任务(定时更新超时的订单)
 * @date 2021-04-11 15:16:29
 * @Version 1.0
 */
@Slf4j
@Service
public class OrderStatusSchedule {

	@Autowired
	private WoopayOrderFeign woopayOrderFeign;

	public void dealOverTimeOrders(){
		//1.查询当前订单表中所有的已超时而未关闭状态的订单并更新为关闭状态
		try {
			woopayOrderFeign.selectAndUpdateOverTimeOrders(SecurityConstants.FROM_IN);
		}catch(Exception e){
			log.error("超时订单信息更新失败！失败原因：{}",e.getMessage());
		}
	}
}
