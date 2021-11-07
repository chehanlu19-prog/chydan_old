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

import cn.hutool.core.io.IoUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.recon.dto.BoaBillTaskDto;
import com.sunyard.woopay.service.recon.entity.BoaBillTask;
import com.sunyard.woopay.service.recon.service.BoaBillTaskService;
import com.sunyard.woopay.service.recon.service.ProcessService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.InputStream;


/**
 * 
 *
 * @author daoq.c
 * @date 2021-05-13 14:48:06
 */
@RestController
@AllArgsConstructor
@RequestMapping("/boabilltask" )
@Api(value = "boabilltask", tags = "管理")
public class BoaBillTaskController {

    @Autowired
    private BoaBillTaskService boaBillTaskService;

    @Autowired
    private ProcessService processService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param boaBillTask 
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('boa_boabilltask_view')" )
    public R getBoaBillTaskPage(Page page, BoaBillTask boaBillTask) {
        return R.ok(boaBillTaskService.pageList(page, boaBillTask));
    }


    /**
     * 通过id查询
     * @param taskId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{taskId}" )
    @PreAuthorize("@pms.hasPermission('boa_boabilltask_view')" )
    public R getById(@PathVariable("taskId" ) Integer taskId) {
        return R.ok(boaBillTaskService.getById(taskId));
    }

    /**
     * 新增
     * @param boaBillTask 
     * @return R
     */
    @ApiOperation(value = "新增", notes = "新增")
    @SysLog("新增" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('boa_boabilltask_add')" )
    public R save(@RequestBody BoaBillTask boaBillTask) {
        return R.ok(boaBillTaskService.save(boaBillTask));
    }

    /**
     * 修改
     * @param boaBillTask 
     * @return R
     */
    @ApiOperation(value = "修改", notes = "修改")
    @SysLog("修改" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('boa_boabilltask_edit')" )
    public R updateById(@RequestBody BoaBillTask boaBillTask) {
        return R.ok(boaBillTaskService.updateById(boaBillTask));
    }

    /**
     * 通过id删除
     * @param taskId id
     * @return R
     */
    @ApiOperation(value = "通过id删除", notes = "通过id删除")
    @SysLog("通过id删除" )
    @DeleteMapping("/{taskId}" )
    @PreAuthorize("@pms.hasPermission('boa_boabilltask_del')" )
    public R removeById(@PathVariable Integer taskId) {
        return R.ok(boaBillTaskService.removeById(taskId));
    }

    /**
     * 提交对账事件任务
     * @param boaBillTaskDto
     * @return
     */
    @Inner(false)
    @ApiOperation(value = "提交对账事件任务", notes = "提交对账事件任务")
    @PostMapping("/task/submit")
    public R submitTask(@RequestBody BoaBillTaskDto boaBillTaskDto) {
        processService.submitTask(boaBillTaskDto);
        return R.ok(Boolean.TRUE);
    }

    /**
     * 通过任务ID查询任务信息关联信息
     * @param id
     * @return
     */
    @GetMapping("/query/{id}")
    public R getTaskById(@PathVariable String id) {
        return R.ok(boaBillTaskService.getTaskById(id));
    }

    /**
     * 追踪流程图片
     * @param id
     * @return
     */
    @Inner(false)
    @GetMapping("/viewImage/{id}")
    public ResponseEntity viewCurrentImage(@PathVariable String id) {
        InputStream imageStream = processService.viewByTaskId(id);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_PNG);
        return new ResponseEntity(IoUtil.readBytes(imageStream), headers, HttpStatus.CREATED);
    }

}
