package com.sunyard.woopay.service.payment.api.feign;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author wd
 * @program: woopay
 * @description: 基础模块feign服务
 * @date 2021-03-29 17:05:46
 * @Version 1.0
 */
@FeignClient(value = "woopay-payment-biz")
public interface WoopayBaseFeign {

	/**
	 * 根据系统编号和网关渠道编号查询对应的网关渠道配置
	 * @param bizSysId
	 * @param gateChnId
	 * @return
	 */
	@PostMapping("/bizsysmchchannelconf/searchBizMchChannellConf")
	ResponseDto searchBizMchChannellConf(@RequestParam (value = "bizSysId") String bizSysId,@RequestParam (value = "gateChnId") String gateChnId);


}
