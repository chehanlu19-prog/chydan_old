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

package com.sunyard.woopay.service.payment.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.service.payment.entity.BizSysMchChannelConf;
import com.sunyard.woopay.service.payment.service.BizSysInfoService;
import com.sunyard.woopay.service.payment.service.BizSysMchChannelConfService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 支付渠道配置表
 *
 * @author pigx code generator
 * @date 2021-01-11 16:13:55
 */
@RestController
@AllArgsConstructor
@RequestMapping("/bizsysmchchannelconf" )
@Api(value = "bizsysmchchannelconf", tags = "支付渠道配置表管理")
public class BizSysMchChannelConfController {

    private final BizSysMchChannelConfService bizSysMchChannelConfService;

    private final BizSysInfoService bizSysInfoService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param bizSysMchChannelConf 支付渠道配置表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('base_bizsysmchchannelconf_view')" )
    public R getBizSysMchChannelConfPage(Page page, BizSysMchChannelConf bizSysMchChannelConf) {
//        QueryWrapper queryWrapper = new QueryWrapper();
//        queryWrapper.like(bizSysMchChannelConf.getGateChnName()!=null,"gate_chn_name",bizSysMchChannelConf.getGateChnName())
//                .eq(bizSysMchChannelConf.getGateChnId()!=null,"gate_chn_id",bizSysMchChannelConf.getGateChnId())
//                .eq(bizSysMchChannelConf.getStatus()!=null,"status",bizSysMchChannelConf.getStatus())
//                .eq(bizSysMchChannelConf.getBizSysId()!=null,"biz_sys_id",bizSysMchChannelConf.getBizSysId()).orderByDesc("id");
        return R.ok(bizSysMchChannelConfService.listAll(page, bizSysMchChannelConf));
    }


    /**
     * 通过id查询支付渠道配置表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('base_bizsysmchchannelconf_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(bizSysMchChannelConfService.getById(id));
    }

    /**
     * 新增支付渠道配置表
     * @param bizSysMchChannelConf 支付渠道配置表
     * @return R
     */
    @ApiOperation(value = "新增支付渠道配置表", notes = "新增支付渠道配置表")
    @SysLog("新增支付渠道配置表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('base_bizsysmchchannelconf_add')" )
    public R save(@RequestBody BizSysMchChannelConf bizSysMchChannelConf) {
        return R.ok(bizSysMchChannelConfService.save(bizSysMchChannelConf));
    }

    /**
     * 修改支付渠道配置表
     * @param bizSysMchChannelConf 支付渠道配置表
     * @return R
     */
    @ApiOperation(value = "修改支付渠道配置表", notes = "修改支付渠道配置表")
    @SysLog("修改支付渠道配置表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('base_bizsysmchchannelconf_edit')" )
    public R updateById(@RequestBody BizSysMchChannelConf bizSysMchChannelConf) {
        return R.ok(bizSysMchChannelConfService.updateById(bizSysMchChannelConf));
    }

    /**
     * 通过id删除支付渠道配置表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除支付渠道配置表", notes = "通过id删除支付渠道配置表")
    @SysLog("通过id删除支付渠道配置表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('base_bizsysmchchannelconf_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(bizSysMchChannelConfService.removeById(id));
    }

    @GetMapping("/gateMch/{gate_mch_Id}")
    public R getParams(@PathVariable("gate_mch_Id") String gateMchId){
        Map<String,String> map=new HashMap<>();
        map.put("appid","123456");
        map.put("wxid","abcdefg");
        List<Map<String,String>> list=new ArrayList<>();
        list.add(map);
        return R.ok(list);
    }

    /**
     * 判断同一业务系统下是否有重复渠道的配置
     * @return
     */
    @PostMapping("/check")
    public R check(@RequestBody BizSysMchChannelConf bizSysMchChannelConf){
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq(bizSysMchChannelConf.getBizSysId()!=null,"biz_sys_id",bizSysMchChannelConf.getBizSysId())
                .eq(bizSysMchChannelConf.getGateChnId()!=null,"gate_chn_id",bizSysMchChannelConf.getGateChnId());
        return R.ok(bizSysMchChannelConfService.count(queryWrapper));
    }

    /**
     * 支付渠道名去重
     * @return
     */
    @PostMapping("/check/checkName")
    public R checkName(@RequestBody BizSysMchChannelConf bizSysMchChannelConf){
        return R.ok(bizSysMchChannelConfService.checkName(bizSysMchChannelConf));
    }


	/**
	 * 根据业务系统编号和网关银行编号查询对应的网关渠道配置信息
	 * @param bizSysId
	 * @param gateChnId
	 * @return
	 */
	@PostMapping("/searchBizMchChannellConf")
	ResponseDto searchBizMchChannellConf(@RequestParam (value = "bizSysId") String bizSysId, @RequestParam (value = "gateChnId") String gateChnId){
    	return ResponseDto.successResp(bizSysMchChannelConfService.searchBizMchChannellConf(bizSysId,gateChnId));
	}

}
