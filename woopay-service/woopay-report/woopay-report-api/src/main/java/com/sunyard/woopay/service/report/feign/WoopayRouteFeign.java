package com.sunyard.woopay.service.report.feign;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.service.report.config.FeignConfig;
import com.sunyard.woopay.service.report.entity.BizSysMchChannelConf;
import com.sunyard.woopay.service.report.entity.BizSysRouteRuleInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author wd
 * @program: woopay
 * @description: 路由feign服务
 * @date 2021-03-23 11:13:24
 * @Version 1.0
 */
@FeignClient(value = "woopay-report-biz", configuration = FeignConfig.class)
public interface WoopayRouteFeign {
	/**
	 * 查询业务系统所有支持的网关业务权限
	 * @param bizSysId
	 * @param bizType
	 * @param appType
	 * @return
	 */
	@PostMapping("/bizSysAuth/findAllPayAuth")
	ResponseDto findAllPayAuth(@RequestParam("bizSysId") String bizSysId,
							   @RequestParam("bizType") String bizType,
							   @RequestParam("appType") String appType);



	/**
	 * 查询路由编号
	 * @param bizSysId
	 * @param gateBankId
	 * @param bizType
	 * @param appType
	 * @return
	 */
	@PostMapping("/bizSysAuth/findOne")
	ResponseDto<String> findOneByAuth(@RequestParam("bizSysId") String bizSysId,
									  @RequestParam("gateBankId") String gateBankId,
									  @RequestParam("bizType") String bizType,
									  @RequestParam("appType") String appType);


	/**
	 * 查询路由规则
	 * @param bizSysId
	 * @param routeId
	 * @param gateBankId
	 * @param txnAmt
	 * @return
	 */
	@PostMapping(value = "/route/findRouteRule")
	ResponseDto<BizSysRouteRuleInfo> findRouteInfo(@RequestParam("bizSysId") String bizSysId,
												   @RequestParam("routeId") String routeId,
												   @RequestParam("gateBankId") String gateBankId,
												   @RequestParam("txnAmt") String txnAmt);


	/**
	 * 查询网关渠道
	 * @param bizSysId
	 * @param gateChnId
	 * @return
	 */
	@PostMapping(value = "/channel/findChannel")
	ResponseDto<BizSysMchChannelConf> findMchChannel(@RequestParam("bizSysId")String bizSysId, @RequestParam("gateChnId")  String gateChnId);

	/**
	 * 查询网关银行
	 * @param bizSysId
	 * @param bizType
	 * @param gateBankId
	 * @return
	 */
	@PostMapping(value ="/gateBank/findOne")
	ResponseDto findOne(@RequestParam("bizSysId") String bizSysId,
							   @RequestParam("bizType") String bizType,
							   @RequestParam("gateBankId") String gateBankId);

	/**
	 * 查询网关支付渠道
	 * @param bizSysId
	 * @return
	 */
	@PostMapping("/channel/findBizSysMchChannelConf")
	R findBizSysMchChannelConf(@RequestParam("bizSysId") String bizSysId);

}



