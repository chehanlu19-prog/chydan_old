package com.sunyard.woopay.service.order.manager;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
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


	/**
	 * 保存异常
	 *
	 * @param expt
	 */
	public void saveExpt(OrderContractExpt expt) {
		orderContractExptService.save(expt);
	}

	/**
	 * 保存异常
	 *
	 * @param list
	 */
	public void saveExpt(List<OrderContractExpt> list) {
		orderContractExptService.saveBatch(list);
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


}
