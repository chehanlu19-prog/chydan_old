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

package com.sunyard.woopay.service.recon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.service.recon.entity.BoaDataBusiness;

import java.util.List;

/**
 * 对账业务数据表
 *
 * @author daoq.c
 * @date 2021-05-10 16:04:15
 */
public interface BoaDataBusinessService extends IService<BoaDataBusiness> {

	List<BoaDataBusiness> findAll(String eventId, String processId);

	List<String> findBoaData(String eventId, String processId);

	BoaDataBusiness findOne(String eventId, String processId, String orderId);
}
