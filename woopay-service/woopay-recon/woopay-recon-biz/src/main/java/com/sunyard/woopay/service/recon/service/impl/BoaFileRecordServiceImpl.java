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
package com.sunyard.woopay.service.recon.service.impl;

import cn.hutool.core.util.ArrayUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.util.FileUtils;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.service.recon.dto.BoaFileRecordDto;
import com.sunyard.woopay.service.recon.entity.BoaFileRecord;
import com.sunyard.woopay.service.recon.enums.BizException;
import com.sunyard.woopay.service.recon.exception.BoaException;
import com.sunyard.woopay.service.recon.mapper.BoaFileRecordMapper;
import com.sunyard.woopay.service.recon.service.BoaFileRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Base64Utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * 对账文件生成记录表
 *
 * @author daoq.c
 * @date 2021-05-10 16:04:15
 */
@Slf4j
@Service
public class BoaFileRecordServiceImpl extends ServiceImpl<BoaFileRecordMapper, BoaFileRecord> implements BoaFileRecordService {

	@Autowired
	private OssService ossService;

	@Override
	public Map<String,String> downloadBill(String bizSysId, String billType, String boaDate) throws IOException {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("biz_sys_id",bizSysId);
		queryWrapper.eq("type",billType);
		queryWrapper.eq("boa_date",boaDate);
		BoaFileRecord boaFileRecord = baseMapper.selectOne(queryWrapper);
		if(boaFileRecord == null){
			throw new BoaException(BizException.BILLFILE_NO_DATA_FAIL);
		}
		InputStream inputStream = ossService.loadStream(boaFileRecord.getBucketName(),boaFileRecord.getFileName());
		if(inputStream == null){
			throw new BoaException(BizException.BILLFILE_NO_DATA_FAIL);
		}
		byte[] bytes = FileUtils.readInputStream(inputStream);
		String data = Base64Utils.encodeToUrlSafeString(bytes);
		Map<String,String> map = new HashMap<>();
		map.put("fileData",data);
		map.put("enTool","org.springframework.util.Base64Utils");
		map.put("fileName",boaFileRecord.getFileName());
		map.put("deMethod","decodeFromUrlSafeString");
		return map;
	}

	@Override
	public Page<BoaFileRecord> pageList(Page page, BoaFileRecordDto boaFileRecordDto) {
		QueryWrapper queryWrapper=new QueryWrapper();
		queryWrapper.eq(boaFileRecordDto.getBizSysId()!=null,"biz_sys_id",boaFileRecordDto.getBizSysId())
				.eq(boaFileRecordDto.getBizUserId()!=null,"biz_user_id",boaFileRecordDto.getBizUserId())
				.orderByDesc("id");
		if(ArrayUtil.isNotEmpty(boaFileRecordDto.getBoaDate())){
			queryWrapper.between("boa_date",boaFileRecordDto.getBoaDate()[0],boaFileRecordDto.getBoaDate()[1]);

		}
		return baseMapper.selectPage(page,queryWrapper);
	}

}
