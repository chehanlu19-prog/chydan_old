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

import com.sunyard.woopay.common.data.datascope.WoopayBaseMapper;
import com.sunyard.woopay.service.recon.entity.BoaDataBusiness;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 对账业务数据表
 *
 * @author daoq.c
 * @date 2021-05-10 16:04:15
 */
@Mapper
public interface BoaDataBusinessMapper extends WoopayBaseMapper<BoaDataBusiness> {

	/*@DS("#last")
	List<BoaDataBusiness> findAll(@Param("eventId") String eventId, @Param("processId") String processId, String dsName);

	@DS("#last")
	List<String> findBoaData(@Param("eventId") String eventId, @Param("processId") String processId, String dsName);
*/

	List<BoaDataBusiness> findAll(@Param("eventId") String eventId, @Param("processId") String processId);

	List<String> findBoaData(@Param("eventId") String eventId, @Param("processId") String processId);

	BoaDataBusiness findOne(@Param("eventId") String eventId, @Param("processId") String processId, @Param("orderId") String orderId);
}
