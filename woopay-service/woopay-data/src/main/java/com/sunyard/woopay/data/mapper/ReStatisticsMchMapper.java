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

package com.sunyard.woopay.data.mapper;

import com.sunyard.woopay.common.data.datascope.WoopayBaseMapper;
import com.sunyard.woopay.data.dto.req.ReOrganFileLogReqDto;
import com.sunyard.woopay.data.dto.resp.TransReportRespDto;
import com.sunyard.woopay.data.entity.ReStatisticsMch;
import com.sunyard.woopay.data.po.CollectionPo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 商户账务统计数据表
 *
 * @author pigx code generator
 * @date 2022-03-06 15:04:44
 */
@Mapper
public interface ReStatisticsMchMapper extends WoopayBaseMapper<ReStatisticsMch> {

	//平台服务费
	String getPayPlatFeeAmt(@Param("storeId")String storeId,@Param("billDate") String billDate);
	//通道手续费
	String getPayGalleryFeeAmt(@Param("storeId")String storeId,@Param("billDate") String billDate);
	//商家实收金额
	String getPayActualAmt(@Param("storeId")String storeId,@Param("billDate") String billDate);
	//待放款的资方垫资金额
	String getWaitFunderPayAmt(@Param("storeId")String storeId,@Param("billDate") String billDate);
	//退款备付金
	String getPayRefundPreAmt(@Param("storeId")String storeId,@Param("billDate") String billDate);
	//拆蛋优惠
	String getPayPlatMktAmt(@Param("storeId")String storeId,@Param("billDate") String billDate);
	//商家支付优惠
	String getPayMchMktAmt(@Param("storeId")String storeId,@Param("billDate") String billDate);
	//退平台服务费
	String getRefPlatFeeAmt(@Param("storeId")String storeId,@Param("billDate") String billDate);
	//退通道手续费
	String getRefGalleryFeeAmt(@Param("storeId")String storeId,@Param("billDate") String billDate);
	//退商家实收金额
	String getRefActualAmt(@Param("storeId")String storeId,@Param("billDate") String billDate);
	//退待放款的资方垫资金额
	String getRefWaitFunderPayAmt(@Param("storeId")String storeId,@Param("billDate") String billDate);
	//退拆蛋优惠
	String getRefPlatMktAmt(@Param("storeId")String storeId,@Param("billDate") String billDate);
	//退商家优惠
	String getRefMchMktAmt(@Param("storeId")String storeId,@Param("billDate") String billDate);
	//支付总金额
	String getPayOrderSumAmt(@Param("storeId")String storeId,@Param("billDate") String billDate);
	//退款总金额
	String getRefOrderSumAmt(@Param("storeId")String storeId,@Param("billDate") String billDate);

	CollectionPo calcInAmt(@Param("organId") String organId, @Param("billDate") String billDate);

	TransReportRespDto calcFeeAmt(@Param("bizContent")ReOrganFileLogReqDto bizContent);

	ReStatisticsMch collectFeeAmt(@Param("storeId")String storeId,@Param("startBillDate") String startBillDate,@Param("endBillDate") String endBillDate);
}
