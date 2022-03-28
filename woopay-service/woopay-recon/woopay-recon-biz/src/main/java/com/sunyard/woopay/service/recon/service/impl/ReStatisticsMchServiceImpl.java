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
import com.sunyard.woopay.data.entity.ReOrderDtlLog;
import com.sunyard.woopay.data.entity.ReStatisticsMch;
import com.sunyard.woopay.data.mapper.CoreOrganInfoMapper;
import com.sunyard.woopay.data.mapper.ReOrderDtlLogMapper;
import com.sunyard.woopay.data.mapper.ReStatisticsMchMapper;
import com.sunyard.woopay.data.po.CollectionPo;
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
	private ReStatisticsMchMapper statisticsMchMapper;

	@Autowired
	private ReOrderDtlLogMapper reOrderDtlLogMapper;

	@Autowired
	private CoreOrganInfoMapper coreOrganInfoMapper;

	@Override
	public R statisticalMch(String billDate) throws Exception {
		//获取对应商户ID

		List<CoreOrganInfo> coreOrganInfos = coreOrganInfoMapper.queryStatisticalOrderId("M");
		boolean success = true;
		for(CoreOrganInfo organInfo:coreOrganInfos){
			List<ReOrderDtlLog> storeIds = reOrderDtlLogMapper.getStoreId(billDate, organInfo.getOrganId());
			for(ReOrderDtlLog info:storeIds){
				//平台服务费
				String payPlatFeeAmt = statisticsMchMapper.getPayPlatFeeAmt(info.getStoreId(),billDate);
				//通道手续费
				String galleryFeeAmt = statisticsMchMapper.getPayGalleryFeeAmt(info.getStoreId(),billDate);
				//商家实收金额 = 商家实收金额+退款备付金
				String payActualAmt = statisticsMchMapper.getPayActualAmt(info.getStoreId(),billDate);
				//退款备付金
				String payRefundPreAmt = statisticsMchMapper.getPayRefundPreAmt(info.getStoreId(),billDate);
				//拆蛋优惠
				String payPlatMktAmt = statisticsMchMapper.getPayPlatMktAmt(info.getStoreId(),billDate);
				//商家支付优惠
				String payMchMktAmt = statisticsMchMapper.getPayMchMktAmt(info.getStoreId(),billDate);
				//退平台服务费
				String refPlatFeeAmt = statisticsMchMapper.getRefPlatFeeAmt(info.getStoreId(),billDate);
				//退通道手续费
				String refGalleryFeeAmt = statisticsMchMapper.getRefGalleryFeeAmt(info.getStoreId(),billDate);
				// 商家实退金额 = 订单总金额 - 通道手续费
				String refActualAmt = statisticsMchMapper.getRefActualAmt(info.getStoreId(),billDate);
				//退拆蛋优惠
				String refPlatMktAmt = statisticsMchMapper.getRefPlatMktAmt(info.getStoreId(),billDate);
				//退商家优惠
				String refMchMktAmt = statisticsMchMapper.getRefMchMktAmt(info.getStoreId(),billDate);
				// 支付总金额
				String payOrderSumAmt = statisticsMchMapper.getPayOrderSumAmt(info.getStoreId(),billDate);
				/*BigDecimal payOrderSumAmt = new BigDecimal(payPlatFeeAmt!=null?payPlatFeeAmt:"0.00").add(new BigDecimal(galleryFeeAmt!=null?galleryFeeAmt:"0.00"));
				payOrderSumAmt = payOrderSumAmt.add(new BigDecimal(payActualAmt!=null?payActualAmt:"0.00"));*/
//				payOrderSumAmt = payOrderSumAmt.add(new BigDecimal(payRefundPreAmt!=null?payRefundPreAmt:"0.00"));
//				payOrderSumAmt = payOrderSumAmt.add(new BigDecimal(payPlatMktAmt!=null?payPlatMktAmt:"0.00"));
//				payOrderSumAmt = payOrderSumAmt.add(new BigDecimal(payMchMktAmt));
				//TODO 退款总金额 = SUM（订单退款金额）
				String refOrderSumAmt = statisticsMchMapper.getRefOrderSumAmt(info.getStoreId(),billDate);
				/*BigDecimal refOrderSumAmt = new BigDecimal(refPlatFeeAmt!=null?refPlatFeeAmt:"0.00").add(new BigDecimal(refGalleryFeeAmt!=null?refGalleryFeeAmt:"0.00"));
				refOrderSumAmt = refOrderSumAmt.add(new BigDecimal(refActualAmt!=null?refActualAmt:"0.00"));
				refOrderSumAmt = refOrderSumAmt.add(new BigDecimal(refPlatMktAmt!=null?refPlatMktAmt:"0.00"));
				refOrderSumAmt = refOrderSumAmt.add(new BigDecimal(refMchMktAmt));*/

				ReStatisticsMch mch = new ReStatisticsMch();
				mch.setMchDataId(sequence.nextNo());
				mch.setStoreId(info.getStoreId());
				mch.setOrganId(info.getMerchantId());
				mch.setBillDate(billDate);
				mch.setPayOrderSumAmt(new BigDecimal(payOrderSumAmt!=null?payOrderSumAmt:"0.00"));
				mch.setPayPlatFeeAmt(new BigDecimal(payPlatFeeAmt!=null?payPlatFeeAmt:"0.00"));
				mch.setPayGalleryFeeAmt(new BigDecimal(galleryFeeAmt!=null?galleryFeeAmt:"0.00"));
				mch.setPayActualAmt(new BigDecimal(payActualAmt!=null?payActualAmt:"0.00"));
				mch.setPayRefundPreAmt(new BigDecimal(payRefundPreAmt!=null?payRefundPreAmt:"0.00"));
				mch.setPayPlatMktAmt(new BigDecimal(payPlatMktAmt!=null?payPlatMktAmt:"0.00"));
				mch.setPayMchMktAmt(new BigDecimal(payMchMktAmt));
				mch.setRefOrderSumAmt(new BigDecimal(refOrderSumAmt!=null?refOrderSumAmt:"0.00"));
				mch.setRefPlatFeeAmt(new BigDecimal(refPlatFeeAmt!=null?refPlatFeeAmt:"0.00"));
				mch.setRefGalleryFeeAmt(new BigDecimal(refGalleryFeeAmt!=null?refGalleryFeeAmt:"0.00"));
				mch.setRefActualAmt(new BigDecimal(refActualAmt!=null?refActualAmt:"0.00"));
				mch.setRefPlatMktAmt(new BigDecimal(refPlatMktAmt!=null?refPlatMktAmt:"0.00"));
				mch.setRefMchMktAmt(new BigDecimal(refMchMktAmt));
				if(!super.save(mch)){
					success = false;
				}
			}
		}
		if(success){
			return R.ok();
		} else {
			return R.failed("商户账务统计失败。");
		}
	}

	@Override
	public CollectionPo collectSettle(String organId, String billDate) {
		return baseMapper.calcInAmt(organId, billDate);
	}

}
