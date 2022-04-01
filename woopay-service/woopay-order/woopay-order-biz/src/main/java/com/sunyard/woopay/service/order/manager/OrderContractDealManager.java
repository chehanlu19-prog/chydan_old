package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.service.order.dto.order.ContractFlowDto;
import com.sunyard.woopay.service.order.sendMerchant.enums.ContractNodeEnums;
import com.sunyard.woopay.service.order.sendMerchant.enums.ContractTypeEnums;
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

		if (dto.getContractType() == null) {
			// 根据节点信息获取合同类型
			if (ContractTypeEnums.TS.getCode().equals(ContractNodeEnums.getTypeByCode(dto.getNode()))) {
				dto.setContractType(ContractTypeEnums.TS.getCode());
			} else {
				dto.setContractType(ContractTypeEnums.AP.getCode());
			}
		}
		//设置订单
		flowManager.setOrderInfo(dto);
		// 设置合同id
		flowManager.setContractId(dto);

		// 执行节点操作
		flowManager.dealFlow(dto);
	}


}
