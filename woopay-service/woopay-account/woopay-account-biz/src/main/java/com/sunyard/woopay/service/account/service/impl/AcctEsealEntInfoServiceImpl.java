/*
 *    Copyright (c) 2018-2025, woopay All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice,
 * this list of conditions and the following disclaimer.
 * Redistributions in binary form must reproduce the above copyright
 * notice, this list of conditions and the following disclaimer in the
 * documentation and/or other materials provided with the distribution.
 * Neither the name of the pig4cloud.com developer nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 * Author: woopay
 */
package com.sunyard.woopay.service.account.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.constant.enums.CertDownloadStatusEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.AcctEsealEntInfo;
import com.sunyard.woopay.data.mapper.AcctEsealEntInfoMapper;
import com.sunyard.woopay.data.mapper.CoreCodeBindInfoMapper;
import com.sunyard.woopay.service.account.service.AcctEsealEntInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 企业电子签章信息表
 *
 * @author pigx code generator
 * @date 2022-03-28 17:34:33
 */
@Service
public class AcctEsealEntInfoServiceImpl extends ServiceImpl<AcctEsealEntInfoMapper, AcctEsealEntInfo> implements AcctEsealEntInfoService {

	@Autowired
	private AcctEsealEntInfoMapper acctEsealEntInfoMapper;

	/**
	 * 查询所有未下载签章图片的企业信息
	 * @return
	 */
	@Override
	public List<AcctEsealEntInfo> unDownloadEnt() {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.in("download_status", CertDownloadStatusEnum.SIDNED.getCode(),CertDownloadStatusEnum.DOWNLOAD_FAILD.getCode());
		return super.list(queryWrapper);
	}

	/**
	 * 更新企业签章信息
	 * @param reqDto
	 * @return
	 */
	@Override
	public boolean updateEntEseal(AcctEsealEntInfo reqDto) {
		if(null == reqDto.getUserId() || null == reqDto.getDownloadStatus()){
			return false;
		}
		return acctEsealEntInfoMapper.updateDownloadStatus(reqDto);
	}
}
