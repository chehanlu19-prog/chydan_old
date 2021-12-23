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

package com.sunyard.woopay.credit.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.constant.enums.CreditStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.credit.entity.CrUserCreditInfo;
import com.sunyard.woopay.credit.service.CrUserCreditInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;


/**
 * 商户授信信息表
 *
 * @author pigx code generator
 * @date 2021-11-19 16:52:07
 */
@RestController
@AllArgsConstructor
@RequestMapping("/merchantcreditinfo" )
@Api(value = "merchantcreditinfo", tags = "商户授信信息表管理")
public class CrMerchantCreditInfoController {

    private final  CrUserCreditInfoService crUserCreditInfoService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param crUserCreditInfo 用户授信信息表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('credit_merchantcreditinfo_view')" )
    public R getCrUserCreditInfoPage(Page page, CrUserCreditInfo crUserCreditInfo) {
		crUserCreditInfo.setType("M");
		crUserCreditInfo.setDeletedFlag(CreditStatusEnum.UNDELETED.getCode());
        return R.ok(crUserCreditInfoService.page(page, Wrappers.query(crUserCreditInfo)));
    }


    /**
     * 通过id查询用户授信信息表
     * @param userCreditId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{userCreditId}" )
    @PreAuthorize("@pms.hasPermission('credit_merchantcreditinfo_view')" )
    public R getById(@PathVariable("userCreditId" ) String userCreditId) {
        return R.ok(crUserCreditInfoService.getById(userCreditId));
    }

    /**
     * 新增用户授信信息表
     * @param crUserCreditInfo 用户授信信息表
     * @return R
     */
    @ApiOperation(value = "新增商户授信信息表", notes = "新增商户授信信息表")
    @SysLog("新增商户授信信息表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('credit_merchantcreditinfo_add')" )
    public R save(@RequestBody CrUserCreditInfo crUserCreditInfo) {
		ParamValidateUtils.validate(crUserCreditInfo);
		crUserCreditInfo.setType("M");
		Boolean isExist = crUserCreditInfoService.userCreditIsExist(crUserCreditInfo);
		if (isExist){
			return R.failed("该机构已存在授信信息");
		}
		//生效时间和失效时间前后判断
		if (crUserCreditInfo.getEffectTime().isAfter(crUserCreditInfo.getInvalidTime())){
			return R.failed("生效时间不能在失效时间之后");
		}
		Boolean info = crUserCreditInfoService.saveInfo(crUserCreditInfo);
		if (info) {
			return R.ok(null,"添加成功");
		}else {
			return R.failed("添加失败");
		}
    }

    /**
     * 修改用户授信信息表
     * @param crUserCreditInfo 用户授信信息表
     * @return R
     */
    @ApiOperation(value = "修改商户授信信息表", notes = "修改商户授信信息表")
    @SysLog("修改商户授信信息表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('credit_merchantcreditinfo_edit')" )
    public R updateById(@RequestBody CrUserCreditInfo crUserCreditInfo) {
		ParamValidateUtils.validate(crUserCreditInfo);
		crUserCreditInfo.setUpdatedTime(LocalDateTime.now());
		//生效时间和失效时间前后判断
		if (crUserCreditInfo.getEffectTime().isAfter(crUserCreditInfo.getInvalidTime())){
			return R.failed("生效时间不能在失效时间之后");
		}
		boolean info = crUserCreditInfoService.updateById(crUserCreditInfo);
		if (info) {
			return R.ok(null,"修改信息成功");
		}else {
			return R.failed("修改失败");
		}
    }

    /**
     * 通过id删除用户授信信息表
     * @param userCreditId id
     * @return R
     */
    @ApiOperation(value = "通过id删除商户授信信息表", notes = "通过id删除商户授信信息表")
    @SysLog("通过id删除商户授信信息表" )
    @DeleteMapping("/{userCreditId}" )
    @PreAuthorize("@pms.hasPermission('credit_merchantcreditinfo_del')" )
    public R removeById(@PathVariable String userCreditId) {
		CrUserCreditInfo crUserCreditInfo = new CrUserCreditInfo();
		crUserCreditInfo.setUserCreditId(userCreditId);
		crUserCreditInfo.setDeletedFlag(DeletedFlagEnum.DELETED.getCode());
		boolean info = crUserCreditInfoService.updateById(crUserCreditInfo);
		if (info) {
			return R.ok(null,"删除信息成功");
		}else {
			return R.failed("删除失败");
		}
    }

}
