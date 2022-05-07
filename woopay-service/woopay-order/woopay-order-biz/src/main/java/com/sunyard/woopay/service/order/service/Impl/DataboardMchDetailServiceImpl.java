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
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.data.entity.DataboardMchDetail;
import com.sunyard.woopay.data.mapper.DataboardMchDetailMapper;
import com.sunyard.woopay.service.order.service.DataboardMchDetailService;
import org.springframework.stereotype.Service;

/**
 * 商户明细看板
 *
 * @author pigx code generator
 * @date 2022-04-28 10:34:20
 */
@Service
public class DataboardMchDetailServiceImpl extends ServiceImpl<DataboardMchDetailMapper, DataboardMchDetail> implements DataboardMchDetailService {

	@Override
	public int saveOrUpdate(DataboardMchDetail databoardMchDetail, String nowDate) {
		QueryWrapper mdWq = new QueryWrapper();
		mdWq.eq("merchant_id",databoardMchDetail.getMerchantId());
		mdWq.eq("mch_detail_date",nowDate);
		DataboardMchDetail mchDetail = baseMapper.selectOne(mdWq);
		if(null == mchDetail){
			return baseMapper.insert(databoardMchDetail);
		}else{
			return baseMapper.updateMchDetail(databoardMchDetail,nowDate);
		}
	}
}
