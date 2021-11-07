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

package com.sunyard.woopay.service.message.controller;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.service.message.manager.MessageNotifyManager;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * 消息事件通知任务
 *
 * @author pigx code generator
 * @date 2021-04-08 20:14:47
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/message/notify")
@Api(value = "messageeventnotifytask", tags = "消息事件通知任务管理")
public class MessageNotifyController {

    private final MessageNotifyManager messageNotifyManager;

    /**
     * 发布消息
     *
     * @param messageNotifyRequest 消息事件通知请求
     * @return R
     */
    @ApiOperation(value = "发布消息", notes = "发布消息通知任务")
//    @SysLog("发布消息")
    @PostMapping("/postMessage")
    @Inner(false)
    public R postMessage(@RequestBody MessageNotifyRequestDto messageNotifyRequest) {
        return R.ok(messageNotifyManager.postMessage(messageNotifyRequest));
    }


    @ApiOperation(value = "发布消息", notes = "发布消息通知任务")
    @PostMapping("/test")
    @Inner(false)
    public JSONObject test(@RequestBody JSONObject request) {
        log.info("收到消息通知:{}", JSONUtil.toJsonStr(request));
        JSONObject result = new JSONObject();
        result.set("result", "S");
        return result;
    }
}
