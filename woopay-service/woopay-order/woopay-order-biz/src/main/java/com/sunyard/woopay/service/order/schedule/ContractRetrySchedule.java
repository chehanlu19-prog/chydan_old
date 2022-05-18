package com.sunyard.woopay.service.order.schedule;

import com.alibaba.nacos.common.utils.CollectionUtils;
import com.sunyard.woopay.data.entity.OrderContractExpt;
import com.sunyard.woopay.service.order.dto.order.ContractFlowDto;
import com.sunyard.woopay.service.order.manager.OrderContractDealManager;
import com.sunyard.woopay.service.order.manager.OrderContractExptManager;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @version 1.0
 * @Description 合同定时任务
 * @Author: lvzhen
 * @Date: 2022/3/31 10:41
 */

@Slf4j
@Service
public class ContractRetrySchedule {

	@Autowired
	private OrderContractExptManager orderContractExptManager;

	@Autowired
	private OrderContractDealManager dealManager;

	@XxlJob("orderContractHandler")
	public void orderContractRetry() {

		// 获取待处理的数据，
		// 组装参数执行。
		log.info("开始执行合同补签操作。");
		List<OrderContractExpt> waitDealList = orderContractExptManager.findWaitDeal();
		if (CollectionUtils.isNotEmpty(waitDealList)) {
			log.info("查询到：{}条异常记录。", waitDealList.size());
			waitDealList.stream().forEach(i -> {
				ContractFlowDto dto = new ContractFlowDto();
				dto.setExptId(i.getId());
				dto.setOrderId(i.getOrderId());
				dto.setNode(i.getExptScences());
				dto.setContractInfoId(i.getContractId());
				if (i.getNodeMsg() != null) {
					dto.setTemplateToken(i.getNodeMsg());
				}
				dto.setSucc();
				dealManager.dealWorkSpace(dto);
			});
		}
		log.info("开始执行合同补签完成。");

	}
}
