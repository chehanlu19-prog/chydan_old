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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.service.recon.dto.BoaResultDto;
import com.sunyard.woopay.service.recon.entity.BoaBillTask;
import com.sunyard.woopay.service.recon.entity.BoaResult;

/**
 * 对账结果汇总表
 *
 * @author daoq.c
 * @date 2021-05-20 16:06:58
 */
public interface BoaResultService extends IService<BoaResult> {

    Page<BoaResult> pageList(Page page, BoaResultDto resultDto);

	/**
	 * 汇总对账结果
	 * @param boaBillTask
	 */
	void countBoaResult(BoaBillTask boaBillTask);
}
