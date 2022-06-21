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
import com.sunyard.woopay.data.entity.DataboardTrx;
import com.sunyard.woopay.data.mapper.DataboardTrxMapper;
import com.sunyard.woopay.data.mapper.OrderLogPayMapper;
import com.sunyard.woopay.data.po.TrxQueryReqDto;
import com.sunyard.woopay.data.po.TrxQueryRespPo;
import com.sunyard.woopay.service.order.dto.resp.TrxQueryRespDto;
import com.sunyard.woopay.service.order.sendMerchant.util.StringUtil;
import com.sunyard.woopay.service.order.service.DataboardTrxService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 交易看板
 *
 * @author pigx code generator
 * @date 2022-04-28 10:34:20
 */
@Service
public class DataboardTrxServiceImpl extends ServiceImpl<DataboardTrxMapper, DataboardTrx> implements DataboardTrxService {

	@Autowired
	public OrderLogPayMapper orderLogPayMapper;

	@Value("${contract.whiteList:}")
	private String writeList;

	@Override
	public TrxQueryRespDto trxQuery(Page page, TrxQueryReqDto trxQueryReqDto) {
		TrxQueryRespDto trxQueryRespDto = new TrxQueryRespDto();
		Page<TrxQueryRespPo> listPage = baseMapper.trxQuery(page,trxQueryReqDto);
		List<TrxQueryRespPo> result = new ArrayList<>();
		List<TrxQueryRespPo> list = listPage.getRecords();
		if(!list.isEmpty()){
			for(TrxQueryRespPo po:list){
				//查询七日动销商户数
				String sevenMovePinNum = orderLogPayMapper.sevenMovePin(writeList,po.getTrxDate().minusDays(7).format(DateTimeFormatter.ofPattern ("yyyyMMdd")),po.getTrxDate().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
				if(StringUtil.isNotEmpty(sevenMovePinNum)){
					po.setSevenMovepinContractorNum(Integer.valueOf(sevenMovePinNum));
				}
				DecimalFormat df = new DecimalFormat("#,###,###,##0.00");
				if(null != po.getTrxTotalAmt()){
					String amt = df.format(new BigDecimal(po.getTrxTotalAmt()));
					po.setTrxTotalAmt(amt);
				}
				if(null != po.getRefundTotalAmt()){
					String amt = df.format(new BigDecimal(po.getRefundTotalAmt()));
					po.setRefundTotalAmt(amt);
				}
				if(null != po.getPayRefundAmt()){
					String amt = df.format(new BigDecimal(po.getPayRefundAmt()));
					po.setPayRefundAmt(amt);
				}
				if(null != po.getBalpmtRefundAmt()){
					String amt = df.format(new BigDecimal(po.getBalpmtRefundAmt()));
					po.setBalpmtRefundAmt(amt);
				}
				if(StringUtil.isNotEmpty(po.getCustUnitPrice())){
					String amt = df.format(new BigDecimal(po.getCustUnitPrice()));
					po.setCustUnitPrice(amt);
				}
				if(StringUtil.isNotEmpty(po.getUnitPrice())){
					String amt = df.format(new BigDecimal(po.getUnitPrice()));
					po.setUnitPrice(amt);
				}
				result.add(po);
			}
		}
		trxQueryRespDto.setList(result);
		trxQueryRespDto.setTotal(listPage.getTotal());
		trxQueryRespDto.setCurrent(listPage.getCurrent());
		trxQueryRespDto.setSize(listPage.getSize());
		return trxQueryRespDto;
	}
}
