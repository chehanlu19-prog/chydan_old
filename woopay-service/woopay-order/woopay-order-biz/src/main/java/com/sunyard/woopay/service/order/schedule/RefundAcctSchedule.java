package com.sunyard.woopay.service.order.schedule;

import com.sunyard.woopay.common.core.constant.enums.ChargeOffStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.RefundStatusEnum;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.service.order.manager.ExecuteRefundAcct;
import com.sunyard.woopay.service.order.service.OrderLogRefundService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @description:退款记账
 * @author: ali.lv
 * @create: 2021/12/21 2:05 下午
 **/
@Slf4j
@Service
@AllArgsConstructor
public class RefundAcctSchedule {
	@Autowired
	private ExecuteRefundAcct executeRefundAcct;
	private final OrderLogRefundService orderLogRefundService;

	/**
	 * 退款记账服务
	 */
	@XxlJob("invokeRefundAcctHandler")
	public void invokeRefundAcct(){
		log.info("退款记账服务开始！");
		//查询所有已经退款的子订单 条件：订单状态为成功，查询日期为3天内的订单
		List<OrderLogRefund> refundList = orderLogRefundService.queryByOrderStatus(RefundStatusEnum.REFUND_SUCCESS.getCode(), "",ChargeOffStatusEnum.WAIT_ACCT.getCode(),"");
		if(refundList.isEmpty()){
			log.info("未查询到可记账的退款订单列表！");
			return;
		}
		for(OrderLogRefund orderLogRefund:refundList){
			try {
				if(!orderLogRefund.getRefundId().equals(orderLogRefund.getPrntRefundId())){
					//执行记账事务
					executeRefundAcct.executeRefundAcct(orderLogRefund);
				}
			}catch (Exception e){
				log.info("当前退款订单号【{}】记账失败",orderLogRefund.getRefundId(),e);
			}
		}
		log.info("退款记账服务结束！");
	}
}
