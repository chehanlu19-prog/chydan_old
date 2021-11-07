package com.sunyard.woopay.service.report.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.service.report.entity.BizSysRouteInfo;

public interface BizSysRouteInfoService extends IService<BizSysRouteInfo> {

	BizSysRouteInfo getOne(String bizSysId, String routeId);

}
