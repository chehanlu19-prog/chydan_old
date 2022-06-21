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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.data.datascope.WoopayBaseMapper;
import com.sunyard.woopay.data.entity.DataboardTrx;
import com.sunyard.woopay.data.po.TrxQueryReqDto;
import com.sunyard.woopay.data.po.TrxQueryRespPo;
import com.sunyard.woopay.data.po.TrxQueryResultPo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 交易看板
 *
 * @author pigx code generator
 * @date 2022-04-28 10:34:20
 */
@Mapper
public interface DataboardTrxMapper extends WoopayBaseMapper<DataboardTrx> {

	Page<TrxQueryRespPo> trxQuery(@Param("page") Page page, @Param("query") TrxQueryReqDto trxQueryReqDto);

	/**
	 * 首付订单数、首付订单人数、交易总金额、动销商户数
	 */
	TrxQueryResultPo trxPay(@Param("merchantId")String merchantId,@Param("exeDate")String exeDate);

	/**
	 * 尾款订单数、尾款订单人数
	 */
	TrxQueryResultPo trxBalpmt(@Param("merchantId")String merchantId,@Param("exeDate")String exeDate);

	/**
	 * 交易退款总金额
	 */
	TrxQueryResultPo trxRefundTotalAmt(@Param("merchantId")String merchantId,@Param("exeDate")String exeDate);

	/**
	 * 首付退款总金额
	 * 尾款退款总金额
	 */
	TrxQueryResultPo refundAmt(@Param("merchantId")String merchantId,@Param("exeDate")String exeDate,@Param("bizType")String bizType);

	/**
	 * 新授信用户交易数
	 */
	TrxQueryResultPo newCreditOrder(@Param("merchantId")String merchantId,@Param("exeDate")String exeDate);

}
