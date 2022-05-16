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
package com.sunyard.woopay.service.order.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.data.dto.resp.order.board.FinanceControlQueryListRespDto;
import com.sunyard.woopay.data.dto.resp.order.board.FinanceControlQueryRespDto;
import com.sunyard.woopay.data.entity.DataboardFinanceControl;
import com.sunyard.woopay.data.mapper.DataboardFinanceControlMapper;
import com.sunyard.woopay.data.po.FinanceControlOrderPo;
import com.sunyard.woopay.data.po.order.board.QueryDataBoardFinancePo;
import com.sunyard.woopay.service.order.dto.req.order.borad.QueryDataBoardFinanceReqDto;
import com.sunyard.woopay.service.order.sendMerchant.util.StringUtil;
import com.sunyard.woopay.service.order.service.DataboardFinanceControlService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

/**
 * 金融监控看板
 *
 * @author pigx code generator
 * @date 2022-04-28 10:34:20
 */
@Service
@Slf4j
public class DataboardFinanceControlServiceImpl extends ServiceImpl<DataboardFinanceControlMapper, DataboardFinanceControl> implements DataboardFinanceControlService {

	@Autowired
	private DataboardFinanceControlMapper databoardFinanceControlMapper;

	@Override
	public int saveOrUpdate(DataboardFinanceControl databoardFinanceControl, String nowDate) {
		//查询资方名称
		String funderName = baseMapper.funderName(databoardFinanceControl.getFunderId());
		if(StringUtil.isNotEmpty(funderName)){
			databoardFinanceControl.setFunderName(funderName);
		}
		QueryWrapper fcWq = new QueryWrapper();
		fcWq.eq("finance_control_date", nowDate);
		fcWq.eq("funder_id", databoardFinanceControl.getFunderId());
		DataboardFinanceControl financeControl = baseMapper.selectOne(fcWq);
		if (null == financeControl) {
			return baseMapper.insert(databoardFinanceControl);
		} else {
			return baseMapper.updateFinanceControl(databoardFinanceControl, nowDate);
		}
	}

	@Override
	public FinanceControlQueryRespDto queryFinanceControl(Page page, QueryDataBoardFinanceReqDto reqDto) {
		QueryDataBoardFinancePo po = new QueryDataBoardFinancePo();
		BeanUtils.copyProperties(reqDto, po);
		if (reqDto.getFinanceControlDate() != null) {
			po.setFinanceControlDate(reqDto.getFinanceControlDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
		}
		Page<FinanceControlQueryListRespDto> list = databoardFinanceControlMapper.queryFinanceControl(page, po);

		return FinanceControlQueryRespDto.builder().total(list.getTotal()).current(list.getCurrent())
				.size(list.getSize()).list(list.getRecords()).build();

	}
}
