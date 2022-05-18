package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.data.entity.OrderContractExpt;
import com.sunyard.woopay.service.order.service.OrderContractExptService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 异常处理
 *
 * @Author: lvzhen
 * @Date: 2022/3/29 15:35
 */
@Slf4j
@Service
public class OrderContractExptManager {


	@Autowired
	private OrderContractExptService orderContractExptService;


	@Autowired
	private OrderContractFlowManager orderContractFlowManager;


	//	@Autowired
	private OrderContractDealManager dealManager;

	/**
	 * 保存异常
	 *
	 * @param expt
	 */
	public void saveExpt(OrderContractExpt expt) {
		orderContractExptService.save(expt);
	}


	public OrderContractExpt getById(int exptId) {
		return orderContractExptService.getById(exptId);
	}

	/**
	 * 更新状态
	 *
	 * @param expt
	 */
	public void updateExptStatus(OrderContractExpt expt) {
		orderContractExptService.updateStatus(expt);
	}


	public List<OrderContractExpt> findWaitDeal() {
		return orderContractExptService.findWaitDeal();
	}


}
