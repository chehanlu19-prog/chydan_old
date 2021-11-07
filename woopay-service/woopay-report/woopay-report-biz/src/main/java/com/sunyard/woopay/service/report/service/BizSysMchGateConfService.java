package com.sunyard.woopay.service.report.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.service.report.entity.BizSysMchGateConf;

import java.util.List;
import java.util.Map;


public interface BizSysMchGateConfService extends IService<BizSysMchGateConf> {

	BizSysMchGateConf getOne(String bizSysId, String gateBankId, String bizType, String appType);

	/**
	 * 查询业务系统支付方式权限
	 * @param bizSysId
	 * @param bizType
	 * @param appType
	 * @return
	 */
	List<Map<String,String>> findBizSysAuth(String bizSysId, String bizType, String appType);
}
