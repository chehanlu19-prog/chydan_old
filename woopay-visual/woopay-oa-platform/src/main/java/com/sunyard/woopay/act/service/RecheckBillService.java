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

package com.sunyard.woopay.act.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.act.dto.RecheckBillDto;
import com.sunyard.woopay.act.dto.RefundOrdDto;
import com.sunyard.woopay.act.entity.RecheckBill;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.exchange.dto.OrderRefundRespDto;

import java.util.Map;

/**
 * @author woopay
 * @date 2018/9/25
 */
public interface RecheckBillService extends IService<RecheckBill> {
	/**
	 * 启动流程、更新请假单状态
	 * @param recheckId
	 * @return
	 */
	Boolean saveStartProcess(Integer recheckId);

	/**
	 * 通过任务ID查询任务信息关联申请单信息
	 * @param id
	 * @return
	 */
	RecheckBillDto getTaskById(String id);

	/**
	 * 通过任务ID查询任务信息关联申请单信息
	 * @param id
	 * @return
	 */
	RecheckBillDto getTaskByProcessInstanceId(String id);

	/**
	 * 审批任务
	 * @param recheckBillDto
	 * @return
	 */
	Boolean submitTask(RecheckBillDto recheckBillDto);

	/**
	 * 创建审核流程
	 * @param refundOrdDto
	 * @return
	 */
	Map<String,Object> taskCreate(RefundOrdDto refundOrdDto);

	/**
	 * 审核
	 * @param recheckBillDto
	 * @return
	 */
	Boolean recheckTaskSubmit(RecheckBillDto recheckBillDto);

	/**
	 * 退款接口
	 * @param jsonContent
	 * @return
	 */
	ApiRespDto<OrderRefundRespDto> orderRefound(String jsonContent);

	Boolean checkTask(String mchOrdId);
}
