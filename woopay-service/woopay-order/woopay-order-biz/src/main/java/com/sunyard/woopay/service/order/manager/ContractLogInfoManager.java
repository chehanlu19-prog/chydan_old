package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.data.entity.ContractLogInfo;
import com.sunyard.woopay.service.order.service.ContractLogInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: lvzhen
 * @Date: 2022/3/29 11:10
 */
@Slf4j
@Service
public class ContractLogInfoManager {


	@Autowired
	private ContractLogInfoService contractLogInfoService;
	
	public void saveLog(ContractLogInfo contractLogInfo) {
		contractLogInfoService.save(contractLogInfo);
	}


}
