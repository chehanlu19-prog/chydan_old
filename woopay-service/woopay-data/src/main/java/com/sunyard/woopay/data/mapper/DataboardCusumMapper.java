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
import com.sunyard.woopay.data.po.CusumOrderPo;
import com.sunyard.woopay.data.po.CusumQueryReqDto;
import com.sunyard.woopay.data.po.CusumQueryRespPo;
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

	int updateCusum(@Param("databoardCusum") DataboardCusum databoardCusum,@Param("nowDate") String nowDate);

	Page<CusumQueryRespPo> cusumQuery(@Param("page") Page page, @Param("query") CusumQueryReqDto cusumQueryReqDto);

	CusumQueryRespPo cusumQuery(@Param("query") CusumQueryReqDto cusumQueryReqDto);

	CusumQueryRespPo cusumQueryByDate(@Param("searchDate") String searchDate);

	CusumOrderPo cusumStageOrder( @Param("merchantId")String merchantId);
	CusumOrderPo cusumAllOrder(@Param("merchantId")String merchantId);
	String cusumCreditOrder();
	String cusumContractor();
	CusumOrderPo cusumOvdOrder(@Param("merchantId")String merchantId);
	String todayOvdOrder(@Param("merchantId")String merchantId);
	String cusumEarlyclear(@Param("nowDate")String nowDate,@Param("merchantId")String merchantId);
}
