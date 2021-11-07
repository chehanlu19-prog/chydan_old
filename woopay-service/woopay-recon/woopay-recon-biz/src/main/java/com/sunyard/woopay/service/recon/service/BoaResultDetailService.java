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
import com.sunyard.woopay.service.recon.entity.BoaBillTask;
import com.sunyard.woopay.service.recon.entity.BoaResultDetail;
import com.sunyard.woopay.service.recon.entity.ErrorReconciliationStatistics;

import java.util.List;

/**
 * 对账结果明细表
 *
 * @author daoq.c
 * @date 2021-05-20 16:06:58
 */
public interface BoaResultDetailService extends IService<BoaResultDetail> {

	ErrorReconciliationStatistics statisticsBoaResult(String eventId, String boaId, String boaDate);

	Page<BoaResultDetail> pageList(Page page,BoaResultDetail boaResultDetail);

	/**
	 * 分页查询对账结果明细
	 * @param pageSize
	 * @param startIndex
	 * @param orderType
	 * @param boaBillTask
	 * @return
	 */
	List<BoaResultDetail> pageBoaResultDetail(int pageSize, int startIndex, String orderType, BoaBillTask boaBillTask);
}
