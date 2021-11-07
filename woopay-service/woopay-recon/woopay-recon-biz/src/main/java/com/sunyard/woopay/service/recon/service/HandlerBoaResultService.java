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
 * @author woopay
 * @date 2018/9/25
 */
public interface HandlerBoaResultService {

	/**
	 * 更新对账结果至订单
	 * @param boaEvent
	 * @param boaBillTask
	 */
	void updateBoaResult(BoaEvent boaEvent, BoaBillTask boaBillTask);

}
