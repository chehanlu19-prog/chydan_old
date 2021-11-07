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

package com.sunyard.woopay.service.calc.controller;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.calc.service.SysNotifyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 
 *
 * @author pigx code generator
 * @date 2021-04-27 15:47:38
 */
@RestController
@AllArgsConstructor
@RequestMapping("/sysnotify" )
@Api(value = "sysnotify", tags = "管理")
public class SysNotifyController {

    private final SysNotifyService sysNotifyService;

    /**
     * 根据系统编号查询通知消息
     *
     * @param bizSysId
     * @return
     */
	@Inner(value = false)
    @ApiOperation(value = "查询业务系统信息", notes = "根据系统编号查询业务系统")
	@GetMapping("/findOne/{biz_sys_id}/{notify_type}" )
	public R findOne(@PathVariable("biz_sys_id" ) String bizSysId,@PathVariable("notify_type" ) String notifyType) {
		return R.ok(sysNotifyService.findOne(bizSysId,notifyType));
	}

	/**
	 * 根据唯一索引查询其通知地址
	 * @param bizSysId
	 * @param notifyType
	 * @return
	 */
	@Inner(value = false)
	@PostMapping("/notifyinfo/selectNotifyUrlByBizAndType")
	ResponseDto<String> selectNotifyUrlByBizAndType(@RequestParam (value = "bizSysId") String bizSysId, @RequestParam (value = "notifyType") String notifyType){
		return ResponseDto.successResp(sysNotifyService.selectNotifyUrlByBizAndType(bizSysId,notifyType));
	}



}
