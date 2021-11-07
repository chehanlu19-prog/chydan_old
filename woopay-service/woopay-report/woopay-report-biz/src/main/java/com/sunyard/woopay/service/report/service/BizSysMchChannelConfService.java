package com.sunyard.woopay.service.report.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.service.report.entity.BizSysMchChannelConf;

import java.util.List;

/**
 * 支付渠道配置表
 *
 * @author pigx code generator
 * @date 2021-02-01 14:39:47
 */
public interface BizSysMchChannelConfService extends IService<BizSysMchChannelConf> {
	BizSysMchChannelConf getOne(String bizSysId, String gateChnId);

	List<BizSysMchChannelConf> findBizSysMchChannelConf(String bizSysId);
}
