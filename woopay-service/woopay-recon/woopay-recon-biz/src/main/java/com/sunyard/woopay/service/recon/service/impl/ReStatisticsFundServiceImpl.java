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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.ReOrderDtlLog;
import com.sunyard.woopay.data.entity.ReStatisticsFund;
import com.sunyard.woopay.data.mapper.CoreOrganInfoMapper;
import com.sunyard.woopay.data.mapper.ReOrderDtlLogMapper;
import com.sunyard.woopay.data.mapper.ReStatisticsFundMapper;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.recon.service.ReOrderDtlLogService;
import com.sunyard.woopay.service.recon.service.ReStatisticsFundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 资方账务统计数据表
 *
 * @author pigx code generator
 * @date 2022-03-06 15:04:44
 */
@Service
public class ReStatisticsFundServiceImpl extends ServiceImpl<ReStatisticsFundMapper, ReStatisticsFund> implements ReStatisticsFundService {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private ReOrderDtlLogService reOrderDtlLogService;

	@Autowired
	private CoreOrganInfoMapper coreOrganInfoMapper;

	@Override
	public R statisticalFund(String billDate) throws Exception{
		//获取对应资方ID
		List<CoreOrganInfo> organList = coreOrganInfoMapper.queryStatisticalOrderId("F");

		boolean success = false;

		for (CoreOrganInfo info : organList) {
			BigDecimal funderPayAmt = new BigDecimal(0);//资金方放款金额
			BigDecimal rfFunderPayAmt = new BigDecimal(0);//退资金方放款金额
			BigDecimal repayAmt = new BigDecimal(0);//还款金额
			BigDecimal rfRepayAmt = new BigDecimal(0);//退还款金额
			BigDecimal mktAmt = new BigDecimal(0);//营销金额
			BigDecimal rfMktAmt = new BigDecimal(0);//退营销金额
			BigDecimal recvAmt = new BigDecimal(0);//应收金额

			//计算支付的金额
			QueryWrapper query = new QueryWrapper();
			query.eq("funder_id",info.getOrganId());
			query.eq("order_type","01");
			List<ReOrderDtlLog> orderDtlList = reOrderDtlLogService.list(query);
			for(ReOrderDtlLog dtlLog:orderDtlList){
				funderPayAmt = funderPayAmt.add(dtlLog.getFunderPayAmt()!=null?dtlLog.getFunderPayAmt():new BigDecimal("0.00"));
				mktAmt = mktAmt.add(dtlLog.getOrderPayAjustAmt()!=null?dtlLog.getOrderPayAjustAmt():new BigDecimal("0.00"));
			}
			//计算退款的金额
			QueryWrapper query1 = new QueryWrapper();
			query1.eq("funder_id",info.getOrganId());
			query1.eq("order_type","02");
			List<ReOrderDtlLog> orderDtlList1 = reOrderDtlLogService.list(query1);

			for(ReOrderDtlLog dtlLog:orderDtlList1){
				rfFunderPayAmt = rfFunderPayAmt.add(dtlLog.getOrderPayAmt()!=null?dtlLog.getOrderPayAmt():new BigDecimal("0.00"));
				rfMktAmt = rfMktAmt.add(dtlLog.getOrderPayAjustAmt()!=null?dtlLog.getOrderPayAjustAmt():new BigDecimal("0.00"));
			}
			//计算还款金额
			QueryWrapper query2 = new QueryWrapper();
			query2.eq("funder_id",info.getOrganId());
			query2.eq("order_type","03");
			List<ReOrderDtlLog> orderDtlList2 = reOrderDtlLogService.list(query2);
			for(ReOrderDtlLog dtlLog:orderDtlList2){
				repayAmt = repayAmt.add(dtlLog.getOrderPayAmt()!=null?dtlLog.getOrderPayAmt():new BigDecimal("0.00"));
			}
			//计算退还款金额
			QueryWrapper query3 = new QueryWrapper();
			query3.eq("funder_id",info.getOrganId());
			query3.eq("refund_type","04");
			List<ReOrderDtlLog> orderDtlList3 = reOrderDtlLogService.list(query3);
			for(ReOrderDtlLog dtlLog:orderDtlList3){
				rfRepayAmt = rfRepayAmt.add(dtlLog.getOrderPayAmt()!=null?dtlLog.getOrderPayAmt():new BigDecimal("0.00"));
			}
			//收入
			BigDecimal in = mktAmt.add(repayAmt);
			in = in.add(rfFunderPayAmt);
			//支出
			BigDecimal out = funderPayAmt.add(rfRepayAmt);
			out = out.add(mktAmt);
			recvAmt = in.subtract(out);

			ReStatisticsFund fund = new ReStatisticsFund();
			fund.setFundDataId(sequence.nextNo());
			fund.setOrganId(info.getOrganId());
			fund.setBillDate(billDate);
			fund.setFunderPayAmt(funderPayAmt);
			fund.setRfFunderPayAmt(rfFunderPayAmt);
			fund.setRepayAmt(repayAmt);
			fund.setRfRepayAmt(rfRepayAmt);
			fund.setRfMktAmt(rfMktAmt);
			fund.setMktAmt(mktAmt);
			fund.setRecvAmt(recvAmt);
			if(super.save(fund)){
				success = true;
			}
		}
		if(success){
			return R.ok();
		} else {
			return R.failed("资方账务统计失败。");
		}
	}
}
