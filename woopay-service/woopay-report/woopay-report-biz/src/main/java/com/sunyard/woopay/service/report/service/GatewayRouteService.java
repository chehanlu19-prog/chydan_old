//package com.sunyard.woopay.service.route.service;
//
//import com.sunyard.woopay.common.core.util.StringUtils;
//import com.sunyard.woopay.common.core.util.enums.StatusEnum;
//import com.sunyard.woopay.service.report.entity.BizSysMchGateConf;
//import com.sunyard.woopay.service.report.entity.BizSysRouteInfo;
//import com.sunyard.woopay.service.report.entity.BizSysRouteRuleInfo;
//import com.sunyard.woopay.service.report.exception.WoopayRouteBizException;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.math.BigDecimal;
//
//@Service
//public class GatewayRouteService {
//	@Autowired
//	private BizSysMchGateConfService bizSysMchGateConfService;
//	@Autowired
//	private BizSysRouteInfoService bizSysRouteInfoService;
//	@Autowired
//	private BizSysRouteRuleInfoService bizSysRouteRuleInfoService;
//
//	public String gatewayRoute (String bizSysId,String gateBankId,String bizType,String money){
//		// 商户网关配置校验
//		BizSysMchGateConf bizSysMchGateConf = bizSysMchGateConfService.getOne(bizSysId, gateBankId, bizType);
//		if(null == bizSysMchGateConf){
//			// 商户网关配置不存在
//			throw WoopayRouteBizException.ORG_GATE_CONF_NOT_EXIST;
//		}else if(StringUtils.equals(bizSysMchGateConf.getStatus(), StatusEnum.ORG_STATU_OFF.value())){
//			// 商户网关配置状态不可用
//			throw WoopayRouteBizException.ORG_GATE_CONF_OFF;
//		}
//
//		// 路由校验
//		BizSysRouteInfo BizSysRouteInfo = bizSysRouteInfoService.getOne(bizSysId,bizSysMchGateConf.getRouteId());
//		if(null == BizSysRouteInfo){
//			// 路由不存在
//			throw WoopayRouteBizException.ROUTE_INFO_NOT_EXIST;
//		}else if(StringUtils.equals(BizSysRouteInfo.getStatus(), StatusEnum.ORG_STATU_OFF.value())){
//			// 路由状态不可用
//			throw WoopayRouteBizException.ROUTE_INFO_STATU_OFF;
//		}
//
//		// 查找路由规则信息
//		BizSysRouteRuleInfo bizSysRouteRuleInfo = bizSysRouteRuleInfoService.getOne(bizSysId,BizSysRouteInfo.getRouteId(), gateBankId, new BigDecimal(money));
//		if(null == bizSysRouteRuleInfo){
//			// 路由规则不存在
//			throw WoopayRouteBizException.ROUTE_RULE_INFO_NOT_EXIST;
//		}else if(StringUtils.equals(bizSysRouteRuleInfo.getStatus(), StatusEnum.ORG_STATU_OFF.value())){
//			// 路由规则状态不可用
//			throw WoopayRouteBizException.ROUTE_RULE_INFO_STATU_OFF;
//		}
//		return bizSysRouteRuleInfo.getGateChnId();
//	}
//}
