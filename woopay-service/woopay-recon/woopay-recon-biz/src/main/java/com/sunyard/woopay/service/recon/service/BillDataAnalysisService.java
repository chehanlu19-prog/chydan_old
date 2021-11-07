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

import com.sunyard.woopay.service.recon.entity.BoaBillTask;
import com.sunyard.woopay.service.recon.entity.BoaEvent;

/**
 * @Author: daoq.c
 * @DateTime: 2021/5/10 0010 19:50
 * @Description: 对账单数据
 */
public interface BillDataAnalysisService {

	/**
	 * 对账单解析
	 * @param boaEvent
	 * @param boaBillTask
	 */
	void billAnalysis(BoaEvent boaEvent, BoaBillTask boaBillTask);
}
