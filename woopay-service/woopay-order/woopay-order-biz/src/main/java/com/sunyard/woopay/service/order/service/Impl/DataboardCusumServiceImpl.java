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
import com.sunyard.woopay.data.entity.DataboardCusum;
import com.sunyard.woopay.data.mapper.DataboardCusumMapper;
import com.sunyard.woopay.data.po.CusumQueryReqDto;
import com.sunyard.woopay.data.po.CusumQueryRespPo;
import com.sunyard.woopay.service.order.dto.resp.CusumQueryRespDto;
import com.sunyard.woopay.service.order.service.DataboardCusumService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 累计看板
 *
 * @author pigx code generator
 * @date 2022-04-28 10:34:20
 */
@Service
public class DataboardCusumServiceImpl extends ServiceImpl<DataboardCusumMapper, DataboardCusum> implements DataboardCusumService {

	@Override
	public int saveOrUpdate(DataboardCusum databoardCusum,String nowDate) {
		//查询有无当日数据
		QueryWrapper todayWq = new QueryWrapper();
		todayWq.eq("cusum_date",nowDate);
		DataboardCusum todayCusum = baseMapper.selectOne(todayWq);
		if(null == todayCusum){
			QueryWrapper yesterdayWq = new QueryWrapper();
			yesterdayWq.eq("cusum_date", LocalDateTime.now().minusDays(1).format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
			DataboardCusum yesterdayCusum = baseMapper.selectOne(yesterdayWq);
			if(null != yesterdayCusum){
				yesterdayCusum.setId(null);
				yesterdayCusum.setCusumDate(LocalDateTime.now());
				yesterdayCusum.setTodayOvdOrderNum(0);
				yesterdayCusum.setCreatedTime(null);
				yesterdayCusum.setUpdatedTime(null);
				baseMapper.insert(yesterdayCusum);//复制昨日数据
			}
		}
		return baseMapper.updateCusum(databoardCusum,nowDate);//update
	}

	@Override
	public CusumQueryRespDto cusumQuery(Page page, CusumQueryReqDto cusumQueryReqDto) {
		CusumQueryRespDto cusumQueryRespDto = new CusumQueryRespDto();
		Page<CusumQueryRespPo> listPage = baseMapper.cusumQuery(page,cusumQueryReqDto);
		List<CusumQueryRespPo> list = listPage.getRecords();
		cusumQueryRespDto.setList(list);
		cusumQueryRespDto.setNum(listPage.getTotal());
		return cusumQueryRespDto;
	}
}
