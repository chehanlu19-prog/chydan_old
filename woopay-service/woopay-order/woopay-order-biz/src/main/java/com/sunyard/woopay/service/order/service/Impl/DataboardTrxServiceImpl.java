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
import com.sunyard.woopay.data.entity.DataboardTrx;
import com.sunyard.woopay.data.mapper.DataboardTrxMapper;
import com.sunyard.woopay.data.po.TrxQueryReqDto;
import com.sunyard.woopay.data.po.TrxQueryRespPo;
import com.sunyard.woopay.service.order.dto.resp.TrxQueryRespDto;
import com.sunyard.woopay.service.order.service.DataboardTrxService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 交易看板
 *
 * @author pigx code generator
 * @date 2022-04-28 10:34:20
 */
@Service
public class DataboardTrxServiceImpl extends ServiceImpl<DataboardTrxMapper, DataboardTrx> implements DataboardTrxService {


	@Override
	public int saveOrUpdate(DataboardTrx databoardTrx, String nowDate) {
		QueryWrapper trxWq = new QueryWrapper();
		trxWq.eq("trx_date",nowDate);
		DataboardTrx todayTrx = baseMapper.selectOne(trxWq);
		if(null == todayTrx){
			return baseMapper.insert(databoardTrx);
		}else{
			return baseMapper.updateTrx(databoardTrx,nowDate);
		}
	}

	@Override
	public TrxQueryRespDto trxQuery(Page page, TrxQueryReqDto trxQueryReqDto) {
		TrxQueryRespDto trxQueryRespDto = new TrxQueryRespDto();
		Page<TrxQueryRespPo> listPage = baseMapper.trxQuery(page,trxQueryReqDto);
		List<TrxQueryRespPo> list = listPage.getRecords();
		trxQueryRespDto.setList(list);
		trxQueryRespDto.setTotal(listPage.getTotal());
		trxQueryRespDto.setCurrent(listPage.getCurrent());
		trxQueryRespDto.setSize(listPage.getSize());
		return trxQueryRespDto;
	}
}
