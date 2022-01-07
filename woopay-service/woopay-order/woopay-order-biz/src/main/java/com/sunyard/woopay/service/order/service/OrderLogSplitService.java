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

package com.sunyard.woopay.service.order.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.order.dto.req.QueryOrderLogSplitReqDto;
import com.sunyard.woopay.service.order.dto.resp.QueryOrderLogSplitRespDto;

import java.util.List;

/**
 * 分账流水表
 *
 * @author pigx code generator
 * @date 2021-11-19 17:12:49
 */
public interface OrderLogSplitService extends IService<OrderLogSplit> {
	boolean saveInfo(OrderLogSplit orderLogSplit);

	/**
	 * 更新分账结果
	 * @param spList
	 * @return
	 */
	boolean updateBatchSplitInfo(List<OrderLogSplit> spList, String status);

	boolean updateSplitStatus(OrderLogSplit orderLogSplit, String splitStatus);

	List<OrderLogSplit> queryOrderLogSplit(String orderId, String splitType);

	QueryOrderLogSplitRespDto queryOrderLogSplitPage(Page page , QueryOrderLogSplitReqDto queryOrderLogSplitReqDto);

}
