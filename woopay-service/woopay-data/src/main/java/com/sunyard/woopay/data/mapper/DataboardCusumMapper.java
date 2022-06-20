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
import com.sunyard.woopay.data.entity.DataboardCusum;
import com.sunyard.woopay.data.po.CusumQueryReqDto;
import com.sunyard.woopay.data.po.CusumQueryRespPo;
import com.sunyard.woopay.data.po.CusumQueryResultPo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 累计看板
 *
 * @author pigx code generator
 * @date 2022-04-28 10:34:20
 */
@Mapper
public interface DataboardCusumMapper extends WoopayBaseMapper<DataboardCusum> {

	Page<CusumQueryRespPo> cusumQuery(@Param("page") Page page, @Param("query") CusumQueryReqDto cusumQueryReqDto);

	CusumQueryRespPo cusumQuery(@Param("query") CusumQueryReqDto cusumQueryReqDto);
	CusumQueryRespPo cusumQueryCompare(@Param("query") CusumQueryReqDto cusumQueryReqDto);
	CusumQueryRespPo cusumQueryByDate(@Param("searchDate") String searchDate);

	/**
	 * 累计订单数、累计下单人数、累计交易总金额、累计服务费收入
	 * 累计全平台订单数、累计全平台下单人数、累计全平台交易总金额
	 */
	CusumQueryResultPo cusumPay(@Param("merchantId")String merchantId, @Param("exeDate")String exeDate, @Param("bizType")String bizType);

	/**
	 * 累计授信成功用户数
	 * @param exeDate
	 * @return
	 */
	CusumQueryResultPo cusumCredit(@Param("exeDate")String exeDate);

	/**
	 * 累计签约商户数
	 */
	CusumQueryResultPo cusumApply(@Param("merchantId")String merchantId,@Param("exeDate")String exeDate);

	/**
	 * 累计逾期订单数、累计曾违约客户数、累计逾期总金额
	 */
	CusumQueryResultPo cusumOvd(@Param("merchantId")String merchantId,@Param("exeDate")String exeDate);

}
