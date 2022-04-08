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

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.ReStatisticsPlat;
import com.sunyard.woopay.data.mapper.CoreOrganInfoMapper;
import com.sunyard.woopay.data.mapper.ReOrderDtlLogMapper;
import com.sunyard.woopay.data.mapper.ReStatisticsPlatMapper;
import com.sunyard.woopay.service.recon.service.ReStatisticsPlatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 平台账务统计数据表
 *
 * @author pigx code generator
 * @date 2022-03-06 15:04:44
 */
@Service
public class ReStatisticsPlatServiceImpl extends ServiceImpl<ReStatisticsPlatMapper, ReStatisticsPlat> implements ReStatisticsPlatService {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private ReOrderDtlLogMapper reOrderDtlLogMapper;

	@Autowired
	private CoreOrganInfoMapper coreOrganInfoMapper;

	@Override
	public R statisticalPlat(String billDate) throws Exception {
	/*	//获取全部订单对账结果明细
		List<ReOrderDtlLog> orderDtlList = reOrderDtlLogService.list();
		//获取对应资方及商户ID
		List<CoreOrganInfo> organList = coreOrganInfoMapper.queryStatisticalOrderId("P");
		BigDecimal platFeeAmt = new BigDecimal(0);//平台服务费
		BigDecimal mktAmt = new BigDecimal(0);//营销金额
		//BigDecimal recvAmt = new BigDecimal(0);//应收金额

		for(ReOrderDtlLog orderDtl:orderDtlList){
			platFeeAmt = platFeeAmt.add(orderDtl.getPlatFeeAmt()!=null?orderDtl.getPlatFeeAmt():new BigDecimal("0.00"));
			mktAmt = mktAmt.add(orderDtl.getOrderSumAjustAmt()!=null?orderDtl.getOrderSumAjustAmt():new BigDecimal("0.00"));
		}
		BigDecimal recvAmt = platFeeAmt.subtract(mktAmt);*/

		//获取对应资方及商户ID
		List<CoreOrganInfo> organList = coreOrganInfoMapper.queryStatisticalOrderId("P");
		ReStatisticsPlat plat = new ReStatisticsPlat();
		plat.setBillDate(billDate);
		plat.setPlatDataId(sequence.nextNo());

		//平台收入 = 平台服务费+收单手续费
		String platRecvAmt = reOrderDtlLogMapper.getPlatRecvAmt(billDate);
		//平台支出 =平台营销金额 + 收单手续费 - 退平台营销金额
		String platOutAmt = reOrderDtlLogMapper.getPlatOutAmt(billDate);
		//平台营销金额
		String platMktAmt = reOrderDtlLogMapper.getPlatMktAmt(billDate);
		//退平台营销金额
		String refundPlatMktAmt = reOrderDtlLogMapper.getRefundPlatMktAmt(billDate);
		//资方垫支金额
		String funderPayAmt = reOrderDtlLogMapper.getFunderPayAmt(billDate);
		//退资方垫支金额
		String refFunderPayAmt = reOrderDtlLogMapper.getRefFunderPayAmt(billDate);
		//首付用户实付金额
		String onePayAmt = reOrderDtlLogMapper.getOnePayAmt(billDate);
		//尾款用户实付金额
		String repayPayAmt = reOrderDtlLogMapper.getRepayPayAmt(billDate);
		//退款订单笔数
		String refundOrderCnt = reOrderDtlLogMapper.getRefundOrderCnt(billDate);
		//退款流水笔数
		String refundSerialCnt = reOrderDtlLogMapper.getRefundSerialCnt(billDate);
		//首付退款金额
		String oneRefundAmt = reOrderDtlLogMapper.getOneRefundAmt(billDate);
		//尾款退款金额
		String repayRefundAmt = reOrderDtlLogMapper.getRepayRefundAmt(billDate);
		//收单手续费退款金额
		String acqRefundFee = reOrderDtlLogMapper.getAcqRefundFee(billDate);
		//收单手续费支付金额
		String acqPayFee = reOrderDtlLogMapper.getAcqPayFee(billDate);
		//中金通道费退款金额
		String galleryRefundFee = reOrderDtlLogMapper.getGalleryRefundFee(billDate);
		//中金通道费支付金额
		String galleryPayFee = reOrderDtlLogMapper.getGalleryPayFee(billDate);
		plat.setPlatRecvAmt(new BigDecimal(platRecvAmt));
		plat.setPlatOutAmt(new BigDecimal(platOutAmt).subtract(new BigDecimal(refundPlatMktAmt)));
		plat.setFunderPayAmt(new BigDecimal(funderPayAmt).subtract(new BigDecimal(refFunderPayAmt)));
		plat.setOnePayAmt(new BigDecimal(onePayAmt));
		plat.setRepayPayAmt(new BigDecimal(repayPayAmt));
		plat.setRefundOrderCnt(refundOrderCnt);
		plat.setRefundSerialCnt(refundSerialCnt);
		plat.setOneRefundAmt(new BigDecimal(oneRefundAmt));
		plat.setRepayRefundAmt(new BigDecimal(repayRefundAmt));
		plat.setAcqPayFee(new BigDecimal(acqRefundFee));
		plat.setAcqRefundFee(new BigDecimal(acqPayFee));
		plat.setGalleryPayFee(new BigDecimal(galleryRefundFee));
		plat.setGalleryRefundFee(new BigDecimal(galleryPayFee));
		plat.setPlatMktAmt(new BigDecimal(platMktAmt));
		plat.setOrganId(organList.get(0).getOrganId());
		if(!super.save(plat)){
			return R.failed("平台账务统计失败。");
		}
		return R.ok();
	}
}
