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
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.ReOrderDtlLog;
import com.sunyard.woopay.data.entity.ReStatisticsMch;
import com.sunyard.woopay.data.mapper.CoreOrganInfoMapper;
import com.sunyard.woopay.data.mapper.ReStatisticsMchMapper;
import com.sunyard.woopay.data.po.CollectionPo;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.recon.service.ReOrderDtlLogService;
import com.sunyard.woopay.service.recon.service.ReStatisticsMchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商户账务统计数据表
 *
 * @author pigx code generator
 * @date 2022-03-06 15:04:44
 */
@Service
public class ReStatisticsMchServiceImpl extends ServiceImpl<ReStatisticsMchMapper, ReStatisticsMch> implements ReStatisticsMchService {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private ReOrderDtlLogService reOrderDtlLogService;

	@Autowired
	private CoreOrganInfoMapper coreOrganInfoMapper;

	@Autowired
	private AccountServiceFeign accountServiceFeign;

	@Override
	public R statisticalMch(String billDate) {
		//获取对应商户ID
		List<CoreOrganInfo> organList = coreOrganInfoMapper.queryStatisticalOrderId("M");
		BigDecimal platFeeAmt = new BigDecimal(0);//平台服务费
		BigDecimal galleryFeeAmt = new BigDecimal(0);//通道手续费
		BigDecimal actualAmt = new BigDecimal(0);//商家到账金额
		BigDecimal funderPayAmt = new BigDecimal(0);//资金方垫资金额
		BigDecimal refundAmt = new BigDecimal(0);//退款金额
		BigDecimal mktAmt = new BigDecimal(0);//营销金额
		BigDecimal pendAmt = new BigDecimal(0);//在途退款
		BigDecimal recvAmt = new BigDecimal(0);//应收金额
		boolean success = false;
		for(CoreOrganInfo info:organList){
			//计算支付的金额
			QueryWrapper query = new QueryWrapper();
			query.eq("merchant_id",info.getOrganId());
			query.eq("order_type","01");
			List<ReOrderDtlLog> orderDtlList = reOrderDtlLogService.list(query);
			for(ReOrderDtlLog dtlLog:orderDtlList){
				platFeeAmt = platFeeAmt.add(dtlLog.getPlatFeeAmt());
				galleryFeeAmt = galleryFeeAmt.add(dtlLog.getGalleryFeeAmt());
				actualAmt = actualAmt.add(dtlLog.getOrderPayAmt());
				funderPayAmt = funderPayAmt.add(dtlLog.getFunderPayAmt());
				mktAmt = mktAmt.add(dtlLog.getOrderPayAjustAmt());
			}
			//计算退款的金额
			QueryWrapper query1 = new QueryWrapper();
			query1.eq("merchant_id",info.getOrganId());
			query1.eq("order_type","02");
			List<ReOrderDtlLog> orderDtlList1 = reOrderDtlLogService.list(query1);
			for(ReOrderDtlLog dtlLog:orderDtlList1){
				refundAmt = recvAmt.add(dtlLog.getOrderPayAmt());
			}
			R<CollectionPo> r1 = accountServiceFeign.countOutPendAmt(info.getOrganId(),"M","517796156869181440",billDate, SecurityConstants.FROM_IN);
			//获取在途退款
			pendAmt = pendAmt.add(r1.getData().getSumAmt());
			//计算应收金额
			recvAmt = actualAmt.subtract(galleryFeeAmt);
			recvAmt = actualAmt.subtract(platFeeAmt);
			recvAmt = actualAmt.subtract(refundAmt);
			recvAmt = actualAmt.subtract(pendAmt);
			recvAmt = actualAmt.add(pendAmt);
			recvAmt = actualAmt.add(funderPayAmt);

			ReStatisticsMch mch = new ReStatisticsMch();
			mch.setMchDataId(sequence.nextNo());
			mch.setOrganId(info.getOrganId());
			mch.setBillDate(billDate);
			mch.setPlatFeeAmt(platFeeAmt);
			mch.setGalleryFeeAmt(galleryFeeAmt);
			mch.setActualAmt(actualAmt);
			mch.setFunderPayAmt(funderPayAmt);
			mch.setRefundAmt(refundAmt);
			mch.setMktAmt(mktAmt);
			mch.setPendAmt(pendAmt);
			mch.setRecvAmt(recvAmt);
			if(super.save(mch)){
				success = true;
			}
		}
		if(success){
			return R.ok();
		} else {
			return R.failed("商户账务统计失败");
		}
	}

	public static void main(String[] args) {
		BigDecimal platFeeAmt = new BigDecimal(10);//平台服务费
		BigDecimal galleryFeeAmt = new BigDecimal(20);//通道手续费
		BigDecimal actualAmt = new BigDecimal(100);//商家到账金额
		BigDecimal funderPayAmt = new BigDecimal(10);//资金方垫资金额
		BigDecimal refundAmt = new BigDecimal(10);//退款金额
		BigDecimal mktAmt = new BigDecimal(30);//营销金额
		BigDecimal pendAmt = new BigDecimal(10);//在途退款
		BigDecimal recvAmt = new BigDecimal(0);//应收金额
		//recvAmt = actualAmt.subtract(galleryFeeAmt.subtract(platFeeAmt.subtract(refundAmt.subtract(pendAmt.add(mktAmt.add(funderPayAmt))))));
		recvAmt = actualAmt.subtract(galleryFeeAmt);
		recvAmt = actualAmt.subtract(platFeeAmt);
		recvAmt = actualAmt.subtract(refundAmt);
		recvAmt = actualAmt.subtract(pendAmt);
		recvAmt = actualAmt.add(pendAmt);
		recvAmt = actualAmt.add(funderPayAmt);
		System.out.println(recvAmt);
	}
}
