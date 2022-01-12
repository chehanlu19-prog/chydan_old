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
package com.sunyard.woopay.service.core.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CoreBizFile;
import com.sunyard.woopay.data.mapper.CoreBizFileMapper;
import com.sunyard.woopay.service.core.service.CoreBizFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * 业务文件表
 *
 * @author pigx code generator
 * @date 2022-01-12 12:14:23
 */
@Service
public class CoreBizFileServiceImpl extends ServiceImpl<CoreBizFileMapper, CoreBizFile> implements CoreBizFileService {
	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Override
	public Boolean saveInfo(CoreBizFile coreBizFile) {
		String fileId=sequence.nextNo();
		coreBizFile.setId(fileId);
		coreBizFile.setBucketName(ossProperties.getBucketName());
		coreBizFile.setBizDate(DateUtils.getDate());
		coreBizFile.setBizType("01");
		coreBizFile.setDeletedFlag("0");
		coreBizFile.set
		return null;
	}
}
