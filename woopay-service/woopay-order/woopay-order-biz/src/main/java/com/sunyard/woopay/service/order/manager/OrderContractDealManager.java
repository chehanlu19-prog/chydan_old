package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.service.order.dto.order.ContractFlowDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 异步执行流程
 *
 * @Author: lvzhen
 * @Date: 2022/3/29 14:38
 */

@Slf4j
@Service
public class OrderContractDealManager {



	@Autowired
	private OrderContractFlowManager flowManager;



	@Async("orderServiceExecutor")
	public void dealWorkSpace(ContractFlowDto dto) {

		flowManager.dealFlow(dto);
	}


}
