package com.sunyard.woopay.service.report.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.service.report.entity.BizSysRouteRuleInfo;

import java.util.List;

public interface BizSysRouteRuleInfoService extends IService<BizSysRouteRuleInfo> {

	List<BizSysRouteRuleInfo> findAll(String bizSysId, String routeId, String gateBankId);
}
