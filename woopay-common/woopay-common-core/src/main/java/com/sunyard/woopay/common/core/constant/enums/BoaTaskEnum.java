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

package com.sunyard.woopay.common.core.constant.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author woopay
 * @date 2018/9/30 对账流程状态
 */
@Getter
@AllArgsConstructor
public enum BoaTaskEnum {

	/**
	 * 任务提交
	 */
	INIT("0", "任务提交"),

	/**
	 * 账单下载
	 */
	DOWNLOAD("1", "账单下载"),

	/**
	 * 账单解析
	 */
	ANALYSIS("2", "账单解析"),

	/**
	 * 账单比对
	 */
	COMPARE("3", "账单比对"),

	/**
	 * 对账完成
	 */
	FINISH("9", "对账完成");

	/**
	 * 类型
	 */
	private final String status;

	/**
	 * 描述
	 */
	private final String description;

}
