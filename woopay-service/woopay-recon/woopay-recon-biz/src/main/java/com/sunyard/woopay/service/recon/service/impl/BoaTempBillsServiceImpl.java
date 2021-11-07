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
import com.sunyard.woopay.service.recon.entity.BoaTempBills;
import com.sunyard.woopay.service.recon.mapper.BoaTempBillsMapper;
import com.sunyard.woopay.service.recon.service.BoaTempBillsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 对账单数据临时表
 *
 * @author daoq.c
 * @date 2021-05-10 16:04:15
 */
@Service
public class BoaTempBillsServiceImpl extends ServiceImpl<BoaTempBillsMapper, BoaTempBills> implements BoaTempBillsService {

	@Autowired
	private BoaTempBillsMapper boaTempBillsMapper;

	@Override
	public List<BoaTempBills> pageQuery(int pageSize, int startIndex, String eventId, String processId) {
		return boaTempBillsMapper.pageQuery(pageSize, startIndex, eventId, processId);
	}
}
