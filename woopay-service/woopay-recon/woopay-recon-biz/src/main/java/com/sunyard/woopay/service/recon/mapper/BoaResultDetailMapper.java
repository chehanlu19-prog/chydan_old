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

package com.sunyard.woopay.service.recon.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.data.datascope.WoopayBaseMapper;
import com.sunyard.woopay.service.recon.entity.BoaResultDetail;
import com.sunyard.woopay.service.recon.entity.ErrorReconciliationStatistics;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;


/**
 * 对账结果明细表
 *
 * @author daoq.c
 * @date 2021-05-20 16:06:58
 */
@Mapper
public interface BoaResultDetailMapper extends WoopayBaseMapper<BoaResultDetail> {

	/**
	 * 统计对账结果
	 * @param eventId
	 * @param processId
	 * @return
	 */
	Map<String,Object> countBoaResult(@Param("eventId") String eventId, @Param("processId") String processId, @Param("boaDate") String boaDate);

	/**
	 * 差错对账统计
	 * @param eventId
	 * @param processId
	 * @param boaDate
	 * @return
	 */
    ErrorReconciliationStatistics statisticsBoaResult(@Param("eventId")String eventId, @Param("processId")String processId,@Param("boaDate") String boaDate);

    Page<BoaResultDetail> pageList(Page page,@Param("info")BoaResultDetail boaResultDetail);

	/**
	 * 分页获取对账结果明细
	 * @param pageSize
	 * @param startIndex
	 * @param eventId
	 * @param processId
	 * @param boaDate
	 * @param orderType
	 * @return
	 */
	List<BoaResultDetail> pageBoaResultDetail(@Param("pageSize") int pageSize, @Param("startIndex") int startIndex,
											  @Param("eventId")String eventId, @Param("processId")String processId, @Param("boaDate") String boaDate, @Param("orderType") String orderType);
}
