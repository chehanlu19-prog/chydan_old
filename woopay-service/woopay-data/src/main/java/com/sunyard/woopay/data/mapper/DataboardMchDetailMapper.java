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
import com.sunyard.woopay.data.dto.resp.order.board.QueryMchAssetsListRespDto;
import com.sunyard.woopay.data.dto.resp.order.board.QueryMchDetailListRespDto;
import com.sunyard.woopay.data.entity.AcctLogApply;
import com.sunyard.woopay.data.entity.DataboardMchDetail;
import com.sunyard.woopay.data.po.MchDetailResultPo;
import com.sunyard.woopay.data.po.order.board.QueryDataBoardMchDetailPo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商户明细看板
 *
 * @author pigx code generator
 * @date 2022-04-28 10:34:20
 */
@Mapper
public interface DataboardMchDetailMapper extends WoopayBaseMapper<DataboardMchDetail> {

	Page<QueryMchDetailListRespDto> queryMchDetail(@Param("page") Page page, @Param("mchReq") QueryDataBoardMchDetailPo po);

	Page<QueryMchAssetsListRespDto> queryMchAssets(@Param("page") Page page, @Param("mchReq") QueryDataBoardMchDetailPo po);

	/**
	 * 查询签约商户
	 */
	List<AcctLogApply> queryAcct(@Param("merchantId")String merchantId,@Param("exeDate")String exeDate,@Param("type") String type);

	/**
	 * 商户交易订单数、商户交易金额、交易客户数
	 */
	MchDetailResultPo mchPay(@Param("merchantId")String merchantId,@Param("exeDate")String exeDate);

	/**
	 * 商户退款订单数,商户退款金额
	 */
	MchDetailResultPo mchRefund(@Param("merchantId")String merchantId,@Param("exeDate")String exeDate);

	/**
	 * 商户线上订单数
	 */
	MchDetailResultPo mchOnlineOrder(@Param("merchantId")String merchantId,@Param("exeDate")String exeDate);

	/**
	 * 商户门店订单数 商户门店动销数
	 */
	MchDetailResultPo mchStoreOrder(@Param("merchantId")String merchantId,@Param("exeDate")String exeDate);

	/**
	 * 商户逾期/回购未偿金额
	 */
	MchDetailResultPo mchBaybackAmt(@Param("merchantId")String merchantId,@Param("exeDate")String exeDate);

	/**
	 * 查询授信信息
	 */
	MchDetailResultPo creditQuery(@Param("merchantId")String merchantId);

}
