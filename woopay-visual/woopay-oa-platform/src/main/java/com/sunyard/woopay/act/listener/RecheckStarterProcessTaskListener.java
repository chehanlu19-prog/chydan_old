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

package com.sunyard.woopay.act.listener;

import com.sunyard.woopay.act.dto.RecheckBillDto;
import com.sunyard.woopay.act.service.RecheckBillService;
import com.sunyard.woopay.common.core.util.SpringContextHolder;
import com.sunyard.woopay.common.data.tenant.TenantContextHolder;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * @author woopay
 * @date 2018/9/27 驳回流程监听器
 */
@Slf4j
public class RecheckStarterProcessTaskListener implements TaskListener {
	/**
	 * 查询发起人
	 * @param delegateTask
	 */
	@Override
	public void notify(DelegateTask delegateTask) {
		SimpMessagingTemplate simpMessagingTemplate = SpringContextHolder.getBean(SimpMessagingTemplate.class);
		RecheckBillService recheckBillService = SpringContextHolder.getBean(RecheckBillService.class);
		RecheckBillDto recheckBillDto = recheckBillService.getTaskByProcessInstanceId(delegateTask.getProcessInstanceId());
		List<String> remindUserList = new ArrayList<>();
		delegateTask.addCandidateUser(recheckBillDto.getUsername());
		remindUserList.add(recheckBillDto.getUsername());

		remindUserList.forEach(user -> {
			String target = String.format("%s-%s", SecurityUtils.getUser().getUsername(),
					TenantContextHolder.getTenantId());
			simpMessagingTemplate.convertAndSendToUser(target, "/remind", delegateTask.getName());
		});
	}

}
