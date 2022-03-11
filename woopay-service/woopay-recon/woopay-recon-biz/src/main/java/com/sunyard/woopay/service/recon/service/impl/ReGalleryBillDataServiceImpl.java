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

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.data.entity.ReGalleryBillData;
import com.sunyard.woopay.data.mapper.ReGalleryBillDataMapper;
import com.sunyard.woopay.service.recon.service.ReGalleryBillDataService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 通道账单数据表
 *
 * @author li.xiang
 * @date 2022-03-03 16:44:37
 */
@Service
public class ReGalleryBillDataServiceImpl extends ServiceImpl<ReGalleryBillDataMapper, ReGalleryBillData> implements ReGalleryBillDataService {

	@Override
	public List<String> findGalleryBillData(String nodeId) {
		return baseMapper.findGalleryBillData(nodeId);
	}
}
