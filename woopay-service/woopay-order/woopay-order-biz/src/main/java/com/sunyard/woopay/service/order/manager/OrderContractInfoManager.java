package com.sunyard.woopay.service.order.manager;

import com.alibaba.nacos.common.utils.CollectionUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.entity.OrderContractInfo;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.order.dto.order.ContractFlowDto;
import com.sunyard.woopay.service.order.sendMerchant.enums.ContractNodeEnums;
import com.sunyard.woopay.service.order.sendMerchant.enums.ContractStatusEnums;
import com.sunyard.woopay.service.order.service.OrderContractInfoService;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author: lvzhen
 * @Date: 2022/3/29 14:38
 */

@Slf4j
@Service
public class OrderContractInfoManager {

	private final static String TITIE_SUB = "的协议";
	@Autowired
	private OrderLogPayService orderLogPayService;
	@Autowired
	private OrderContractInfoService orderContractInfoService;
	@Autowired
	private OrderContractDealManager dealManager;

	@Value("${contract.whiteList:}")
	private String writerList;

	@Value("${contract.whiteAmount:10}")
	private String whiteAmount;


	// 生成合同
	public void signContract(String orderId, String payOrderTime) {
		log.info("开始处理订单：{}的合同流程.", orderId);

		//生成合同记录
		OrderLogPay orderLogPay = orderLogPayService.queryByOrderId(orderId, null);
		if (orderLogPay != null) {
			// 增加白名单判断：如果商户命中，并且金额小于指定金额，则不生成合同。
			if (StringUtils.isNotEmpty(writerList)) {
				List<String> collect = Arrays.stream(writerList.split(","))
						.filter(i -> StringUtils.equals(i, orderLogPay.getMerchantId())).collect(Collectors.toList());
				if (CollectionUtils.isNotEmpty(collect) && orderLogPay.getOrderSumAmt().compareTo(new BigDecimal(whiteAmount)) < 0) {
					log.info("合同：{}的商户为：{}，金额为：{}，无须生成合同。", orderId, orderLogPay.getMerchantId(), orderLogPay.getOrderSumAmt());
					return;
				}
			}
			log.info("插入合同记录.");
			OrderContractInfo info = new OrderContractInfo();
			info.setOrderId(orderLogPay.getOrderId());
			info.setOutOrderId(orderLogPay.getOutOrderId());
			info.setFunderId(orderLogPay.getFunderId());
			info.setFunderName(orderLogPay.getFunderName());
			info.setMerchantId(orderLogPay.getMerchantId());
			info.setMerchantName(orderLogPay.getMerchantName());
			info.setCustomerId(orderLogPay.getCustomerId());
			info.setCustomerName(orderLogPay.getCustomerName());
			info.setTsContractStatus(ContractStatusEnums.CT_DOING.getCode());
			info.setApContractStatus(ContractStatusEnums.CT_DOING.getCode());
			info.setCreatedTime(LocalDateTime.now());
			info.setUpdatedTime(LocalDateTime.now());
			info.setTsDownloadType("01");
			info.setApDownloadType("01");
			info.setSubject(orderLogPay.getSubject() + TITIE_SUB);
			boolean result = orderContractInfoService.save(info);
			if (!result) {
				log.error("合同记录表插入异常");
				return;
			}

			// 此时响应时间还没设置到数据库中。
			orderLogPay.setOrderPayTime(payOrderTime);

			// 执行用户合同组
			final ContractFlowDto dto = new ContractFlowDto();
			dto.setOrderId(orderId);
			dto.setOrderLogPay(orderLogPay);
			dto.setNode(ContractNodeEnums.TS_NODE_101.getNode());
			dto.setContractInfoId(info.getId());
			dto.setSucc();
			dealManager.dealWorkSpace(dto);
			// 执行商务合同组
			final ContractFlowDto dto2 = new ContractFlowDto();
			dto2.setOrderId(orderId);
			dto2.setOrderLogPay(orderLogPay);
			dto2.setContractInfoId(info.getId());
			dto2.setNode(ContractNodeEnums.AP_NODE_201.getNode());
			dto2.setSucc();
			dealManager.dealWorkSpace(dto2);
		}


	}

	//更新状态
	public void updateStatus(Long id, String contractId, String type) {
		orderContractInfoService.updateStatus(id, contractId, type);
	}

	public void updateContractId(Long id, String contrarctId, String type) {
		orderContractInfoService.updateContractId(id, contrarctId, type);
	}

	public OrderContractInfo getById(Long id) {
		return orderContractInfoService.getById(id);
	}

	public void updateCustomName(Long id, String cName) {
		orderContractInfoService.updateCustomName(id, cName);
	}

}
