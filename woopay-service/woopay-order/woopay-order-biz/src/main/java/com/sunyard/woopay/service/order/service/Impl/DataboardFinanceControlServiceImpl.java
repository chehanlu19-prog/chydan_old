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
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.dto.resp.EarlyclearRespDto;
import com.sunyard.woopay.data.dto.resp.order.board.FinanceControlQueryListRespDto;
import com.sunyard.woopay.data.dto.resp.order.board.FinanceControlQueryRespDto;
import com.sunyard.woopay.data.entity.DataboardFinanceControl;
import com.sunyard.woopay.data.mapper.DataboardFinanceControlMapper;
import com.sunyard.woopay.data.po.order.board.QueryDataBoardFinancePo;
import com.sunyard.woopay.service.order.dto.req.order.borad.QueryDataBoardFinanceReqDto;
import com.sunyard.woopay.service.order.sendMerchant.util.StringUtil;
import com.sunyard.woopay.service.order.service.DataboardFinanceControlService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
	public int saveOrUpdate(DataboardFinanceControl databoardFinanceControl, String nowDate,String merchantId) {
		QueryWrapper fcWq = new QueryWrapper();
		fcWq.eq("finance_control_date", nowDate);
		fcWq.eq("funder_id", databoardFinanceControl.getFunderId());
		DataboardFinanceControl financeControl = baseMapper.selectOne(fcWq);
		if (null == financeControl) {
			//查询昨日资方看板数据
			QueryWrapper ydayfcWq = new QueryWrapper();
			ydayfcWq.eq("finance_control_date",  LocalDateTime.now().minusDays(1).format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
			ydayfcWq.eq("funder_id", databoardFinanceControl.getFunderId());
			DataboardFinanceControl ydayFinanceControl = baseMapper.selectOne(ydayfcWq);
			if(null == ydayFinanceControl){
				//累计逾期总金额
				String cusumOvdAmt = baseMapper.cusumOvdAmt(databoardFinanceControl.getFunderId(),merchantId);
				if(StringUtil.isNotEmpty(cusumOvdAmt)){
					databoardFinanceControl.setCusumOverdueAmt(new BigDecimal(cusumOvdAmt));
				}
				//在贷余额
				String onloanAmt = baseMapper.onloanAmt(databoardFinanceControl.getFunderId(),merchantId);
				if(StringUtil.isNotEmpty(onloanAmt)){
					databoardFinanceControl.setOnloanTotalAmt(new BigDecimal(onloanAmt));
				}
				//累计提前清账数
				List<EarlyclearRespDto> earlyClearNum = baseMapper.cusumEarlyclearNum(databoardFinanceControl.getFunderId(),merchantId);
				if(earlyClearNum.isEmpty()){
					databoardFinanceControl.setCusumEarlyclearNum(0);
				}else{
					databoardFinanceControl.setCusumEarlyclearNum(earlyClearNum.size());
				}
				//累计放款总金额
				String cusumLoanAmt = baseMapper.cusumLoanAmt(databoardFinanceControl.getFunderId(),merchantId);
				if(StringUtil.isNotEmpty(cusumLoanAmt)){
					databoardFinanceControl.setCusumLoanAmt(new BigDecimal(cusumLoanAmt));
				}
				//处于逾期状态总金额
				String overdueStatusAmt = baseMapper.overdueStatusAmt(databoardFinanceControl.getFunderId(),merchantId);
				if(StringUtils.isNotEmpty(overdueStatusAmt)){
					databoardFinanceControl.setOverdueStatusAmt(new BigDecimal(overdueStatusAmt));
				}
			}else{
				if(null != ydayFinanceControl.getOnloanTotalAmt()){
					databoardFinanceControl.setOnloanTotalAmt(ydayFinanceControl.getOnloanTotalAmt());//在贷余额
				}
				if(null != databoardFinanceControl.getOvdTotalAmt()){
					databoardFinanceControl.setCusumOverdueAmt(ydayFinanceControl.getCusumOverdueAmt().add(databoardFinanceControl.getOvdTotalAmt()));//累计逾期总金额
					databoardFinanceControl.setOverdueStatusAmt(ydayFinanceControl.getOverdueStatusAmt().add(databoardFinanceControl.getOvdTotalAmt()));//处于逾期状态总金额
				}else{
					databoardFinanceControl.setCusumOverdueAmt(ydayFinanceControl.getCusumOverdueAmt());
					databoardFinanceControl.setOverdueStatusAmt(ydayFinanceControl.getOverdueStatusAmt());
				}
				if(null != ydayFinanceControl.getCusumEarlyclearNum()){
					databoardFinanceControl.setCusumEarlyclearNum(ydayFinanceControl.getCusumEarlyclearNum());//累计提前清账数
				}
				if(null != ydayFinanceControl.getCusumLoanAmt()){
					databoardFinanceControl.setCusumLoanAmt(ydayFinanceControl.getCusumLoanAmt());//累计放款总金额
				}
			}
			return baseMapper.insert(databoardFinanceControl);
		} else {
			if(null != databoardFinanceControl.getOvdTotalAmt()){
				databoardFinanceControl.setCusumOverdueAmt(databoardFinanceControl.getOvdTotalAmt().add(financeControl.getCusumOverdueAmt()));
				databoardFinanceControl.setOverdueStatusAmt(databoardFinanceControl.getOvdTotalAmt().add(financeControl.getOverdueStatusAmt()));
			}

			return baseMapper.updateFinanceControl(databoardFinanceControl, nowDate);
		}
	}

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
		Page<FinanceControlQueryListRespDto> list = databoardFinanceControlMapper.queryFinanceControl(page, po);

		return FinanceControlQueryRespDto.builder().total(list.getTotal()).current(list.getCurrent())
				.size(list.getSize()).list(list.getRecords()).build();

	}
}
