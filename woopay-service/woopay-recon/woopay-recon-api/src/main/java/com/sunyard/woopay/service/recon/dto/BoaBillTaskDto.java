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

package com.sunyard.woopay.service.recon.dto;

import com.sunyard.woopay.service.recon.entity.BoaBillTask;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;
import java.util.List;

/**
 * 对账任务
 *
 * @author daoq.c
 * @date 2021-05-10 16:04:15
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BoaBillTaskDto extends BoaBillTask {

	/**
	 * 任务ID
	 */
	private String taskId;

	/**
	 * 流程实例ID
	 */
	private String processInstanceId;

	/**
	 * 任务提交时间
	 */
	private Date time;

	/**
	 * 连线信息
	 */
	private List<String> flagList;

	private String taskFlag;

}
