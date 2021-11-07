package com.sunyard.woopay.service.report.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.service.report.entity.BizSysRouteInfo;
import com.sunyard.woopay.service.report.mapper.BizSysRouteInfoMapper;
import com.sunyard.woopay.service.report.service.BizSysRouteInfoService;
import org.springframework.stereotype.Service;

@Service
public class BizSysRouteInfoServiceImpl extends ServiceImpl<BizSysRouteInfoMapper, BizSysRouteInfo> implements BizSysRouteInfoService {

	@Override
	public BizSysRouteInfo getOne(String bizSysId, String routeId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("biz_sys_id",bizSysId);
		queryWrapper.eq("route_id",routeId);
		return getOne(queryWrapper);
	}
}
