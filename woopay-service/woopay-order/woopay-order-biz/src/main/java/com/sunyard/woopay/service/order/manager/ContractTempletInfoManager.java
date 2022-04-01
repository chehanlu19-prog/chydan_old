package com.sunyard.woopay.service.order.manager;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.data.entity.ContractTempletInfo;
import com.sunyard.woopay.service.order.service.ContractTempletInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @version 1.0
 * @Description
 * @Author: lvzhen
 * @Date: 2022/3/29 22:01
 */

@Slf4j
@Service
public class ContractTempletInfoManager {

	@Autowired
	private ContractTempletInfoService contractTempletInfoService;


	public ContractTempletInfo getInfoByOrder(String founderId, String templetCategory, String type) {
		LambdaQueryWrapper<ContractTempletInfo> wrapper = Wrappers.lambdaQuery();
		wrapper.eq(ContractTempletInfo::getFunderId, founderId);
		wrapper.eq(ContractTempletInfo::getTempletCategory, templetCategory);
		wrapper.eq(ContractTempletInfo::getChannelType, type);
		wrapper.last(" order by id desc limit 1");
		return contractTempletInfoService.getOne(wrapper);
	}


}
