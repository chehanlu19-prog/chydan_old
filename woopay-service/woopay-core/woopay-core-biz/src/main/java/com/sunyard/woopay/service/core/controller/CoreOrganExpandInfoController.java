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

package com.sunyard.woopay.service.core.controller;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kuye.chydan.service.core.dto.req.OrganExpendInfoQueryDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.data.entity.CoreOrganExpandInfo;
import com.sunyard.woopay.service.core.dto.req.BindConfirmDto;
import com.sunyard.woopay.service.core.dto.req.IncomeApplyInfoDto;
import com.sunyard.woopay.service.core.dto.req.SignApplyInfoDto;
import com.sunyard.woopay.service.core.manager.OpenSignManager;
import com.sunyard.woopay.service.core.service.CoreOrganExpandInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


/**
 * 机构扩展信息表
 *
 * @author pigx code generator
 * @date 2021-11-19 15:26:43
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/coreorganexpandinfo" )
@Api(value = "机构扩展信息表管理", tags = "内部接口-机构扩展信息表管理")
public class CoreOrganExpandInfoController {

    @Autowired
    private OpenSignManager openSignManager;

    private final  CoreOrganExpandInfoService coreOrganExpandInfoService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param coreOrganExpandInfo 机构扩展信息表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
//    @PreAuthorize("@pms.hasPermission('core_coreorganexpandinfo_view')" )
    public R getCoreOrganExpandInfoPage(Page page, CoreOrganExpandInfo coreOrganExpandInfo) {
        return R.ok(coreOrganExpandInfoService.page(page, Wrappers.query(coreOrganExpandInfo)));
    }


    /**
     * 通过id查询机构扩展信息表
     * @param organExpandId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{organExpandId}" )
//    @PreAuthorize("@pms.hasPermission('core_coreorganexpandinfo_view')" )
    public R getById(@PathVariable("organExpandId" ) String organExpandId) {
        return R.ok(coreOrganExpandInfoService.getById(organExpandId));
    }

    /**
     * 新增机构扩展信息表
     * @param coreOrganExpandInfo 机构扩展信息表
     * @return R
     */
    @ApiOperation(value = "新增机构扩展信息表", notes = "新增机构扩展信息表")
    @SysLog("新增机构扩展信息表" )
    @PostMapping
//    @PreAuthorize("@pms.hasPermission('core_coreorganexpandinfo_add')" )
    public R save(@RequestBody CoreOrganExpandInfo coreOrganExpandInfo) {
		log.info("新增机构扩展信息：{}", JSONUtil.toJsonStr(coreOrganExpandInfo));
        return coreOrganExpandInfoService.saveInfo(coreOrganExpandInfo);
    }

    /**
     * 修改机构扩展信息表
     * @param coreOrganExpandInfo 机构扩展信息表
     * @return R
     */
    @ApiOperation(value = "修改机构扩展信息表", notes = "修改机构扩展信息表")
    @SysLog("修改机构扩展信息表" )
    @PutMapping
//    @PreAuthorize("@pms.hasPermission('core_coreorganexpandinfo_edit')" )
    public R updateById(@RequestBody CoreOrganExpandInfo coreOrganExpandInfo) {
        return R.ok(coreOrganExpandInfoService.updateById(coreOrganExpandInfo));
    }

    /**
     * 通过id删除机构扩展信息表
     * @param organExpandId id
     * @return R
     */
    @ApiOperation(value = "通过id删除机构扩展信息表", notes = "通过id删除机构扩展信息表")
    @SysLog("通过id删除机构扩展信息表" )
    @DeleteMapping("/{organExpandId}" )
//    @PreAuthorize("@pms.hasPermission('core_coreorganexpandinfo_del')" )
    public R removeById(@PathVariable String organExpandId) {
        return R.ok(coreOrganExpandInfoService.removeById(organExpandId));
    }

	/**
	 * 获取开户维护信息
	 * @param organId
	 * @return
	 */
	@Inner(false)
	@GetMapping("/getOpenWindowData/{organId}")
	public R getOpenWindowData(@PathVariable String organId){
		return R.ok(coreOrganExpandInfoService.getOpenWindowData(organId));
	}

	/**
	 * 影印件上传
	 * @param coreOrganExpandInfo
	 * @return
	 */
//	@Inner(value = false)
	@PostMapping("/uploadImage")
	@ApiOperation(value = "影印件采集提交", notes = "影印件采集提交(organId必传)，code=0为成功，其他均为失败")
	public R uploadImage(@RequestBody CoreOrganExpandInfo coreOrganExpandInfo){
		log.info("影印件采集提交：{}", JSONUtil.toJsonStr(coreOrganExpandInfo));
		return coreOrganExpandInfoService.uploadImage(coreOrganExpandInfo,"01");
	}

	/**
	 * 影印件补发上传
	 * @param coreOrganExpandInfo
	 * @return
	 */
//	@Inner(value = false)
	@PostMapping("/retry/uploadImage")
	@ApiOperation(value = "影印件采集提交", notes = "影印件采集提交(organId必传)，code=0为成功，其他均为失败")
	public R retryUploadImage(@RequestBody CoreOrganExpandInfo coreOrganExpandInfo){
		log.info("影印件采集提交：{}", JSONUtil.toJsonStr(coreOrganExpandInfo));
		return coreOrganExpandInfoService.uploadImage(coreOrganExpandInfo,"00");
	}

	/**
	 * 绑卡提交
	 * @param coreOrganExpandInfo
	 * @return
	 */
//	@Inner(value = false)
	@PostMapping("/bindBankCard")
	@ApiOperation(value = "绑卡提交", notes = "绑卡提交(organId必传)，code=0为成功，其他均为失败")
	public R bindBankCard(@RequestBody CoreOrganExpandInfo coreOrganExpandInfo){
		log.info("绑卡提交：{}", JSONUtil.toJsonStr(coreOrganExpandInfo));
		return coreOrganExpandInfoService.bindBankCard(coreOrganExpandInfo);
	}

	/**
	 * 绑卡确认
	 * @param bindConfirmDto
	 * @return
	 */
//	@Inner(value = false)
	@PostMapping("/bindBankCardComfirm")
	@ApiOperation(value = "绑卡确认", notes = "绑卡确认 返回code=0为成功，其他均为失败")
	public R bindBankCardComfirm(@RequestBody BindConfirmDto bindConfirmDto){
		bindConfirmDto.setSMSCode(bindConfirmDto.getAmount1());
		log.info("绑卡确认：{}", JSONUtil.toJsonStr(bindConfirmDto));
		return coreOrganExpandInfoService.bindCardConfirm(bindConfirmDto);
	}
    /**
     * 签约申请
     * @param signApplyInfoDto
     * @return
     */
//    @Inner(value = false)
    @PostMapping("/sign/apply")
    @ApiOperation(value = "签约申请", notes = "签约申请(organId必传)")
    public com.kuye.chydan.common.core.constant.R signApply(@RequestBody SignApplyInfoDto signApplyInfoDto){
		log.info("签约申请：{}", JSONUtil.toJsonStr(signApplyInfoDto));
        return openSignManager.signApply(signApplyInfoDto);
    }

    /**
     * 进件申请
     * @param incomeApplyInfoDto
     * @return
     */
//    @Inner(value = false)
    @PostMapping("/income/apply")
    @ApiOperation(value = "进件申请", notes = "进件申请(organId必传)")
    public com.kuye.chydan.common.core.constant.R incomeApply(@RequestBody IncomeApplyInfoDto incomeApplyInfoDto){
		log.info("进件申请：{}", JSONUtil.toJsonStr(incomeApplyInfoDto));
        return openSignManager.incomeApply(incomeApplyInfoDto);
    }


	/**
	 * 开户申请
	 * @param coreOrganExpandInfo
	 * @return
	 */
//	@Inner(value = false)
	@PostMapping("/account/open")
	@ApiOperation(value = "开户申请", notes = "开户申请(organId必传)")
	public R openAccountApply(@RequestBody CoreOrganExpandInfo coreOrganExpandInfo){
		log.info("开户申请：{}", JSONUtil.toJsonStr(coreOrganExpandInfo));
		return coreOrganExpandInfoService.openAccountApply(coreOrganExpandInfo);
	}

	/**
	 * 根据机构号，类型获取扩展表信息
	 *
	 * @param dto
	 * @return
	 */
	@Inner(false)
	@PostMapping("/getOrganExpandParamByName")
	public R<CoreOrganExpandInfo> getOrganExpandParamByName(@RequestBody OrganExpendInfoQueryDto dto) {
		log.info("根据机构id：{}，类型：{}查询扩展表信息");
		return R.ok(coreOrganExpandInfoService.findOneNotDel(dto.getOrganId(),dto.getParamName()));
	}
}
