package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogSplitService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description:账户中心记账
 * @Auther: li.xiang
 * @create: 2021/12/7
 */
@Slf4j
@Service
@AllArgsConstructor
public class BookKeepingManage {

	private final OrderLogSplitService orderLogSplitService;
	private final OrderLogPayService orderLogPayService;
	/**
	 * 账户中心记账
	 * @return
	 */
	public void bookKeeping(List<OrderLogSplit> bookList,String orderId){
		//todo 通知账户中心分账结果

		//批量更新分账信息 2-已分账、3-已记账
		orderLogSplitService.updateBatchSplitInfo(bookList,"3");

		//更新支付订单表的订单状态为：已分账
		OrderLogPay orderLogPay = new OrderLogPay();
		orderLogPay.setSplitStatus("3");
		orderLogPay.setOrderId(orderId);
		orderLogPayService.updateById(orderLogPay);
	}
}
