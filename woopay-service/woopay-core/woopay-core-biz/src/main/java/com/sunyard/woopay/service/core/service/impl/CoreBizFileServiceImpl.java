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

import cn.hutool.core.io.IoUtil;
import com.amazonaws.services.s3.model.S3Object;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.sunyard.woopay.common.core.constant.enums.BlngSrcTpEnum;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.oss.OssProperties;
import com.sunyard.woopay.common.oss.service.OssTemplate;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CoreBizFile;
import com.sunyard.woopay.data.mapper.CoreBizFileMapper;
import com.sunyard.woopay.service.core.service.CoreBizFileService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;

/**
 * 业务文件表
 *
 * @author pigx code generator
 * @date 2022-01-12 12:14:23
 */
@Service
@AllArgsConstructor
@Slf4j
public class CoreBizFileServiceImpl extends ServiceImpl<CoreBizFileMapper, CoreBizFile> implements CoreBizFileService {
	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	public final OssProperties ossProperties;

	public final OssTemplate minioTemplate;

	@Override
	public Boolean saveInfo(CoreBizFile coreBizFile) {
//		String fileId=sequence.nextNo();
//		coreBizFile.setId(fileId);
//		coreBizFile.setBucketName(ossProperties.getBucketName());
//		coreBizFile.setBizDate(DateUtils.getDate());
//		coreBizFile.setBizType("01");
//		coreBizFile.setDeletedFlag("0");
		return null;
	}

	@Override
	public void getFile(String bucket, String fileName, HttpServletResponse response) {
		try (S3Object s3Object = minioTemplate.getObject(bucket, fileName)) {
			response.setContentType("application/octet-stream; charset=UTF-8");
			IoUtil.copy(s3Object.getObjectContent(), response.getOutputStream());
		}
		catch (Exception e) {
			log.error("文件读取异常: {}", e.getLocalizedMessage());
		}
	}

	@Override
	public Page<CoreBizFile> pageInfo(Page page, CoreBizFile coreBizFile) {
		WoopayUser woopayUser= SecurityUtils.getUser();
		QueryWrapper<CoreBizFile> coreBizFileQueryWrapper=new QueryWrapper<>();
		if (!woopayUser.getOrganType().equals(BlngSrcTpEnum.PLATFORM.getCode())){
			coreBizFileQueryWrapper.eq("organ_id",woopayUser.getOrganId());
		}
		coreBizFileQueryWrapper.eq(coreBizFile.getBizDate()!=null,"biz_date",coreBizFile.getBizDate()).
				eq(coreBizFile.getStatus()!=null,"status",coreBizFile.getStatus()).orderByDesc("id");

		return baseMapper.selectPage(page,coreBizFileQueryWrapper);
	}

	@Override
	public Boolean updateInfo(CoreBizFile coreBizFile) {
		QueryWrapper<CoreBizFile> coreBizFileQueryWrapper=new QueryWrapper<>();
		coreBizFileQueryWrapper.eq("id",coreBizFile.getId());
		coreBizFileQueryWrapper.eq("status",coreBizFile.getStatus());

		return SqlHelper.retBool(baseMapper.update(coreBizFile,coreBizFileQueryWrapper));
	}
}
