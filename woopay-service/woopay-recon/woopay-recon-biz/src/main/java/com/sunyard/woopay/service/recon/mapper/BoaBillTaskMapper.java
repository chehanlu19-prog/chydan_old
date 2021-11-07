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
import com.sunyard.woopay.service.recon.entity.BoaBillTask;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 
 *
 * @author daoq.c
 * @date 2021-05-13 14:48:06
 */
@Mapper
public interface BoaBillTaskMapper extends WoopayBaseMapper<BoaBillTask> {

	int save(BoaBillTask boaBillTask);

	void updateTask(@Param("id") String id, @Param("state") String state);

	List<BoaBillTask> findAll(@Param("bizSysId") String bizSysId, @Param("boaDate") String boaDate, @Param("eventType") String eventType);
}

