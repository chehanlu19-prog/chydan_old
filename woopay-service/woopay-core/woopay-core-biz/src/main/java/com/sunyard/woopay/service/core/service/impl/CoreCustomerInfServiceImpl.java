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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.data.mapper.CoreCustomerInfMapper;
import com.sunyard.woopay.service.core.service.CoreCustomerInfService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 客户基本信息表
 *
 * @author pigx code generator
 * @date 2021-11-19 16:31:00
 */
@Service
public class CoreCustomerInfServiceImpl extends ServiceImpl<CoreCustomerInfMapper, CoreCustomerInf> implements CoreCustomerInfService {

	@Override
	public Page<CoreCustomerInf> pageInfo(Page page,CoreCustomerInf coreCustomerInf) {
		QueryWrapper queryWrapper=new QueryWrapper();
		queryWrapper.like(StringUtils.isNotBlank(coreCustomerInf.getCustomerId()) ,"customer_id",coreCustomerInf.getCustomerId())
				.like(StringUtils.isNotBlank( coreCustomerInf.getCustomerName()),"customer_name",coreCustomerInf.getCustomerName())
				.eq( StringUtils.isNotBlank(coreCustomerInf.getPhoneNumber()),"phone_number",coreCustomerInf.getPhoneNumber())
				.eq(StringUtils.isNotBlank(coreCustomerInf.getCustomerStatus()),"customer_status",coreCustomerInf.getCustomerStatus())
				.eq(StringUtils.isNotBlank(coreCustomerInf.getRealNameStatus()),"real_name_status",coreCustomerInf.getRealNameStatus())
				.eq(StringUtils.isNotBlank(coreCustomerInf.getFaceRecognition()),"face_recognition",coreCustomerInf.getFaceRecognition())
				.orderByDesc("CREATED_TIME","UPDATED_TIME","customer_id");
		return baseMapper.selectPage(page,queryWrapper);
	}

    @Override
    public List<CoreCustomerInf> selectDicAll() {
		QueryWrapper queryWrapper=new QueryWrapper();
		return baseMapper.selectList(queryWrapper);
    }
}
