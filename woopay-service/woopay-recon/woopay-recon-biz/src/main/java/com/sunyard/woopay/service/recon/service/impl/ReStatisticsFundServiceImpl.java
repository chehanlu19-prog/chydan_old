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
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.ReStatisticsFund;
import com.sunyard.woopay.data.mapper.CoreOrganInfoMapper;
import com.sunyard.woopay.data.mapper.ReOrderDtlLogMapper;
import com.sunyard.woopay.data.mapper.ReStatisticsFundMapper;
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
	private CoreOrganInfoMapper coreOrganInfoMapper;

	@Autowired
	private ReOrderDtlLogMapper reOrderDtlLogMapper;

	@Autowired
	private ReOrderDtlLogService reOrderDtlLogService;

	@Override
	public R statisticalFund(String billDate) throws Exception{
		//获取对应资方ID
		List<CoreOrganInfo> organList = coreOrganInfoMapper.queryStatisticalOrderId("F");

		boolean success = false;

		for (CoreOrganInfo info : organList) {
			BigDecimal funderPayAmt = new BigDecimal(0);
			BigDecimal repayAmt = new BigDecimal(0);
			BigDecimal mchRefundAmt = new BigDecimal(0);
			BigDecimal refundCustAmt = new BigDecimal(0);
			BigDecimal funderPayTotalAmt = new BigDecimal(0);

			// 资金方放款金额（元）
			String sumFunderPayAmt = reOrderDtlLogMapper.funderPayAmtCollection(billDate, info.getOrganId());
			if(StringUtils.isNotEmpty(sumFunderPayAmt)){
				funderPayAmt = new BigDecimal(sumFunderPayAmt);
			}
			// 还款金额（元）
			String sumRepayAmt = reOrderDtlLogMapper.funderOrderSumAmtCollection(billDate, info.getOrganId());
			if(StringUtils.isNotEmpty(sumRepayAmt)){
				repayAmt = new BigDecimal(sumRepayAmt);
			}
			// 商家退款金额（元）
			String sumMchRefundAmt = reOrderDtlLogMapper.funderPayAmtCollection1(billDate, info.getOrganId());
			if(StringUtils.isNotEmpty(sumMchRefundAmt)){
				mchRefundAmt = new BigDecimal(sumMchRefundAmt);
			}
			// 资方退客户金额（元）
			String sumRefundCustAmt = reOrderDtlLogMapper.funderOrderSumAmtCollection1(billDate, info.getOrganId());
			if(StringUtils.isNotEmpty(sumRefundCustAmt)){
				refundCustAmt = new BigDecimal(sumRefundCustAmt);
			}
			// 资方总垫资金额 = 资方放款金额+资方退客户金额-商家退款金额-还款金额
			funderPayTotalAmt = funderPayAmt.add(refundCustAmt).subtract(repayAmt).subtract(mchRefundAmt);

			// 记录资方账户统计
			ReStatisticsFund fund = new ReStatisticsFund();
			fund.setFundDataId(sequence.nextNo());
			fund.setOrganId(info.getOrganId());
			fund.setBillDate(billDate);
			fund.setFunderPayAmt(funderPayAmt);
			fund.setRepayAmt(repayAmt);
			fund.setRefundCustAmt(refundCustAmt);
			fund.setMchRefundAmt(mchRefundAmt);
			fund.setFunderPayTotalAmt(funderPayTotalAmt);

			//资方放款总笔数
			QueryWrapper mchQuery = new QueryWrapper();
			mchQuery.eq("funder_id",info.getOrganId());
			mchQuery.eq("order_type","01");
			mchQuery.eq("pay_type","01");
			mchQuery.eq("funder_pay_status","6");
			mchQuery.eq("bill_date",billDate);
			mchQuery.eq("pay_type","01");
			mchQuery.eq("funder_pay_status","6");
			int payCnt = reOrderDtlLogService.count(mchQuery);
			fund.setPayCnt(String.valueOf(payCnt));
			//尾款支付总笔数
			QueryWrapper mchQuery1 = new QueryWrapper();
			mchQuery1.eq("funder_id",info.getOrganId());
			mchQuery1.eq("order_type","03");
			mchQuery1.eq("bill_date",billDate);
			mchQuery1.apply("order_id != prnt_order_id","");
			int payCnt1 = reOrderDtlLogService.count(mchQuery1);
			fund.setRepayCnt(String.valueOf(payCnt1));
			//退款订单总笔数
			QueryWrapper mchQuery2 = new QueryWrapper();
			mchQuery2.eq("funder_id",info.getOrganId());
			mchQuery2.eq("order_type","02");
			mchQuery2.eq("funder_pay_status","6");
			mchQuery2.eq("bill_date",billDate);
			mchQuery2.eq("funder_pay_status","6");
			mchQuery.eq("pay_type","01");
			mchQuery2.apply("order_id = prnt_order_id","");
			int refundCnt = reOrderDtlLogService.count(mchQuery2);
			fund.setRefundCnt(String.valueOf(refundCnt));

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

	@Override
	public ReStatisticsFund collectFeeAmt(String organId, String startBillDate, String endBillDate) {
		return baseMapper.collectFeeAmt(organId,startBillDate,endBillDate);
	}
}
