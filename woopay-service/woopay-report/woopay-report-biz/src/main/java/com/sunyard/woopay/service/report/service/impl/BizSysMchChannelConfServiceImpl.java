package com.sunyard.woopay.service.report.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.service.report.entity.BizSysMchChannelConf;
import com.sunyard.woopay.service.report.mapper.BizSysMchChannelConfMapper;
import com.sunyard.woopay.service.report.service.BizSysMchChannelConfService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 支付渠道配置表
 *
 * @author pigx code generator
 * @date 2021-02-01 14:39:47
 */
@Service
public class BizSysMchChannelConfServiceImpl extends ServiceImpl<BizSysMchChannelConfMapper, BizSysMchChannelConf> implements BizSysMchChannelConfService {


	@Override
	public BizSysMchChannelConf getOne(String bizSysId, String gateChnId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("biz_sys_id",bizSysId);
		queryWrapper.eq("gate_chn_id",gateChnId);
		return getOne(queryWrapper);
	}

	@Override
	public List<BizSysMchChannelConf> findBizSysMchChannelConf(String bizSysId) {
		List<BizSysMchChannelConf> bizSysMchChannelConfs = baseMapper.selectList(
				Wrappers.lambdaQuery(BizSysMchChannelConf.class)
						.eq(BizSysMchChannelConf::getBizSysId, bizSysId));
		return bizSysMchChannelConfs;
	}
}
