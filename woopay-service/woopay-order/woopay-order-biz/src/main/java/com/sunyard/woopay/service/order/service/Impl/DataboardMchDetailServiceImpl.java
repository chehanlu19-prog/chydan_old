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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.data.dto.resp.order.board.QueryMchAssetsListRespDto;
import com.sunyard.woopay.data.dto.resp.order.board.QueryMchAssetsRespDto;
import com.sunyard.woopay.data.dto.resp.order.board.QueryMchDetailListRespDto;
import com.sunyard.woopay.data.dto.resp.order.board.QueryMchDetailRespDto;
import com.sunyard.woopay.data.entity.DataboardMchDetail;
import com.sunyard.woopay.data.mapper.DataboardMchDetailMapper;
import com.sunyard.woopay.data.po.order.board.QueryDataBoardMchDetailPo;
import com.sunyard.woopay.service.order.dto.req.order.borad.QueryDataBoardMchDetailReqDto;
import com.sunyard.woopay.service.order.sendMerchant.util.StringUtil;
import com.sunyard.woopay.service.order.service.DataboardMchDetailService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 商户明细看板
 *
 * @author pigx code generator
 * @date 2022-04-28 10:34:20
 */
@Service
public class DataboardMchDetailServiceImpl extends ServiceImpl<DataboardMchDetailMapper, DataboardMchDetail> implements DataboardMchDetailService {

	@Autowired
	private DataboardMchDetailMapper databoardMchDetailMapper;

	/**
	 * 查询商户明细看板
	 *
	 * @param reqDto
	 * @return
	 */
	@Override
	public QueryMchDetailRespDto queryMchDetail(Page page, QueryDataBoardMchDetailReqDto reqDto) {
		QueryDataBoardMchDetailPo po = new QueryDataBoardMchDetailPo();
		BeanUtils.copyProperties(reqDto, po);
		if (reqDto.getMchDetailStartDate() != null) {
			po.setMchDetailStartDate(reqDto.getMchDetailStartDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
		}
		if (reqDto.getMchDetailEndDate() != null) {
			po.setMchDetailEndDate(reqDto.getMchDetailEndDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
		}
		Page<QueryMchDetailListRespDto> dtoList = databoardMchDetailMapper.queryMchDetail(page, po);
		List<QueryMchDetailListRespDto> result = new ArrayList<>();
		List<QueryMchDetailListRespDto> list = dtoList.getRecords();
		if(!list.isEmpty()){
			for(QueryMchDetailListRespDto respDto:list){
				DecimalFormat df = new DecimalFormat("#,###,###,##0.00");
				if(null != respDto.getPayTotalAmt()){
					String amt = df.format(new BigDecimal(respDto.getPayTotalAmt()));
					respDto.setPayTotalAmt(amt);
				}
				if(StringUtil.isNotEmpty(respDto.getCustUnitPrice())){
					String amt = df.format(new BigDecimal(respDto.getCustUnitPrice()));
					respDto.setCustUnitPrice(amt);
				}
				if(null != respDto.getRefundTotalAmt()){
					String amt = df.format(new BigDecimal(respDto.getRefundTotalAmt()));
					respDto.setRefundTotalAmt(amt);
				}
				if(null != respDto.getServiceFeeIncome()){
					String amt = df.format(new BigDecimal(respDto.getServiceFeeIncome()));
					respDto.setServiceFeeIncome(amt);
				}
				result.add(respDto);
			}
		}
		return QueryMchDetailRespDto.builder().total(dtoList.getTotal())
				.current(dtoList.getCurrent()).size(dtoList.getSize()).list(result)
				.build();
	}

	/**
	 * 查询商户资产看板
	 *
	 * @param reqDto
	 * @return
	 */
	@Override
	public QueryMchAssetsRespDto queryMchAssets(Page page, QueryDataBoardMchDetailReqDto reqDto) {
		QueryDataBoardMchDetailPo po = new QueryDataBoardMchDetailPo();
		BeanUtils.copyProperties(reqDto, po);
		if (reqDto.getMchDetailStartDate() != null) {
			po.setMchDetailStartDate(reqDto.getMchDetailStartDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
		}
		if (reqDto.getMchDetailEndDate() != null) {
			po.setMchDetailEndDate(reqDto.getMchDetailEndDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
		}
		Page<QueryMchAssetsListRespDto> dtoList = databoardMchDetailMapper.queryMchAssets(page, po);
		List<QueryMchAssetsListRespDto> result = new ArrayList<>();
		List<QueryMchAssetsListRespDto> list = dtoList.getRecords();
		if(!list.isEmpty()){
			for(QueryMchAssetsListRespDto respDto:list){
				DecimalFormat df = new DecimalFormat("#,###,###,##0.00");
				if(StringUtil.isNotEmpty(respDto.getMerchantDefaultQuota()) && !"-".equals(respDto.getMerchantDefaultQuota())){
					String amt = df.format(new BigDecimal(respDto.getMerchantDefaultQuota()));
					respDto.setMerchantDefaultQuota(amt);
				}
				if(StringUtil.isNotEmpty(respDto.getMerchantUsableQuota()) && !"-".equals(respDto.getMerchantUsableQuota())){
					String amt = df.format(new BigDecimal(respDto.getMerchantUsableQuota()));
					respDto.setMerchantUsableQuota(amt);
				}
				if(StringUtil.isNotEmpty(respDto.getMchOvdOrderAmt())){
					String amt = df.format(new BigDecimal(respDto.getMchOvdOrderAmt()));
					respDto.setMchOvdOrderAmt(amt);
				}
				result.add(respDto);
			}
		}
		return QueryMchAssetsRespDto.builder().total(dtoList.getTotal()).current(dtoList.getCurrent())
				.size(dtoList.getSize()).list(result).build();
	}
}
