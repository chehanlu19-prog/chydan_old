package com.sunyard.woopay.service.report.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.service.report.entity.BizSysRouteRuleInfo;
import com.sunyard.woopay.service.report.mapper.BizSysRouteRuleInfoMapper;
import com.sunyard.woopay.service.report.service.BizSysRouteRuleInfoService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BizSysRouteRuleInfoServiceImpl extends ServiceImpl<BizSysRouteRuleInfoMapper, BizSysRouteRuleInfo> implements BizSysRouteRuleInfoService {

	@Override
	public List<BizSysRouteRuleInfo> findAll(String bizSysId,String routeId, String gateBankId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("biz_sys_id", bizSysId);
		queryWrapper.eq("route_id", routeId);
		queryWrapper.eq("gate_bank_id", gateBankId);
		queryWrapper.eq("status", "N");
		return list(queryWrapper);
	}

}
