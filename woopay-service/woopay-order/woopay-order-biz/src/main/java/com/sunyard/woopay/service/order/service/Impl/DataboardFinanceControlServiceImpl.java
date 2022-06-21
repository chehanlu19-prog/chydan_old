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
import com.sunyard.woopay.data.dto.resp.order.board.FinanceControlQueryListRespDto;
import com.sunyard.woopay.data.dto.resp.order.board.FinanceControlQueryRespDto;
import com.sunyard.woopay.data.dto.resp.order.board.QueryMchDetailListRespDto;
import com.sunyard.woopay.data.entity.DataboardFinanceControl;
import com.sunyard.woopay.data.mapper.DataboardFinanceControlMapper;
import com.sunyard.woopay.data.po.order.board.QueryDataBoardFinancePo;
import com.sunyard.woopay.service.order.dto.req.order.borad.QueryDataBoardFinanceReqDto;
import com.sunyard.woopay.service.order.service.DataboardFinanceControlService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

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
	public FinanceControlQueryRespDto queryFinanceControl(Page page, QueryDataBoardFinanceReqDto reqDto) {
		QueryDataBoardFinancePo po = new QueryDataBoardFinancePo();
		BeanUtils.copyProperties(reqDto, po);
		if (reqDto.getFinanceControlStartDate() != null) {
			po.setFinanceControlStartDate(reqDto.getFinanceControlStartDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
		}
		if (reqDto.getFinanceControlEndDate() != null) {
			po.setFinanceControlEndDate(reqDto.getFinanceControlEndDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
		}
		Page<FinanceControlQueryListRespDto> dtoList = databoardFinanceControlMapper.queryFinanceControl(page, po);
		List<FinanceControlQueryListRespDto> result = new ArrayList<>();
		List<FinanceControlQueryListRespDto> list = dtoList.getRecords();
		if(!list.isEmpty()){
			for(FinanceControlQueryListRespDto respDto:list){
				DecimalFormat df = new DecimalFormat("#,###,###,##0.00");
				if(null != respDto.getLoanTotalAmt()){
					String amt = df.format(new BigDecimal(respDto.getLoanTotalAmt()));
					respDto.setLoanTotalAmt(amt);
				}
				if(null != respDto.getReturnTotalAmt()){
					String amt = df.format(new BigDecimal(respDto.getReturnTotalAmt()));
					respDto.setReturnTotalAmt(amt);
				}
				if(null != respDto.getOnLoanAmt()){
					String amt = df.format(new BigDecimal(respDto.getOnLoanAmt()));
					respDto.setOnLoanAmt(amt);
				}
				if(null != respDto.getOvdTotalAmt()){
					String amt = df.format(new BigDecimal(respDto.getOvdTotalAmt()));
					respDto.setOvdTotalAmt(amt);
				}
				if(null != respDto.getCusumOverdueAmt()){
					String amt = df.format(new BigDecimal(respDto.getCusumOverdueAmt()));
					respDto.setCusumOverdueAmt(amt);
				}
				if(null != respDto.getOvdRepayAmt()){
					String amt = df.format(new BigDecimal(respDto.getOvdRepayAmt()));
					respDto.setOvdRepayAmt(amt);
				}
				if(null != respDto.getTodayBuybackAmt()){
					String amt = df.format(new BigDecimal(respDto.getTodayBuybackAmt()));
					respDto.setTodayBuybackAmt(amt);
				}
				if(null != respDto.getCusumBuybackAmt()){
					String amt = df.format(new BigDecimal(respDto.getCusumBuybackAmt()));
					respDto.setCusumBuybackAmt(amt);
				}
				result.add(respDto);
			}
		}
		return FinanceControlQueryRespDto.builder().total(dtoList.getTotal()).current(dtoList.getCurrent())
				.size(dtoList.getSize()).list(result).build();
	}
}
