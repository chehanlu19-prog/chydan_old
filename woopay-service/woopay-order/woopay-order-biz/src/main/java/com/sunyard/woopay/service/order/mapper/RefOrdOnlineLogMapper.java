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

package com.sunyard.woopay.service.order.mapper;

import com.sunyard.woopay.common.data.datascope.WoopayBaseMapper;
import com.sunyard.woopay.service.order.dto.RefundOrderDto;
import com.sunyard.woopay.service.order.po.RefOrdOnlineLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 线上退款日志表
 *
 * @author pigx code generator
 * @date 2021-03-09 14:32:27
 */
@Mapper
public interface RefOrdOnlineLogMapper extends WoopayBaseMapper<RefOrdOnlineLog> {

	/**
	 * 分页查询退款订单数据
	 * @param pageSize
	 * @param startIndex
	 * @param boaDate
	 * @param gateChnId
	 * @return
	 */
	List<RefundOrderDto> pageQueryRefundOrder(@Param("pageSize") int pageSize,
											  @Param("startIndex") int startIndex,
											  @Param("boaDate") String boaDate,
											  @Param("bizSysId") String bizSysId,
											  @Param("gateChnId") String gateChnId);
}
