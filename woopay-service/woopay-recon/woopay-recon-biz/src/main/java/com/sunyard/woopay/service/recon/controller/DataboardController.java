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

package com.sunyard.woopay.service.recon.controller;

import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.recon.schedule.DataboardSchedule;
import io.swagger.annotations.Api;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 数据看板
 *
 * @author ali.lv
 * @date 2022-06-13 16:44:37
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/databoard" )
@Api(value = "databoard", tags = "数据看板")
public class DataboardController {

    private final DataboardSchedule databoardSchedule;

    /**
     * 执行看板
     */
	@Inner(value = false)
    @PostMapping("/excute")
    public void excute() {
		databoardSchedule.databoardHandler();
    }
}
