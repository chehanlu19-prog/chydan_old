/*
 *
 *      Copyright (c) 2018-2025, woopay All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the pig4cloud.com developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: woopay
 *
 */

package com.sunyard.woopay.admin.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.kuye.chydan.common.core.dto.v2.WoopayUser;
import com.sunyard.woopay.admin.api.dto.SysDeptDto;
import com.sunyard.woopay.admin.api.entity.SysDept;
import com.sunyard.woopay.admin.api.entity.SysDeptRelation;
import com.sunyard.woopay.admin.service.SysDeptRelationService;
import com.sunyard.woopay.admin.service.SysDeptService;
import com.sunyard.woopay.common.core.constant.enums.OrganTypeEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import io.swagger.annotations.Api;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;

/**
 * <p>
 * 部门管理 前端控制器
 * </p>
 *
 * @author woopay
 * @since 2018-01-20
 */
@RestController
@AllArgsConstructor
@RequestMapping("/dept")
@Api(value = "dept", tags = "部门管理模块")
@Slf4j
public class SysDeptController {

    private final SysDeptRelationService relationService;

    private final SysDeptService sysDeptService;

    /**
     * 通过ID查询
     *
     * @param id ID
     * @return SysDept
     */
    @GetMapping("/{id}")
    public R getById(@PathVariable Integer id) {
        return R.ok(sysDeptService.getById(id));
    }

    /**
     * 返回树形菜单集合
     *
     * @return 树形菜单
     */
    @GetMapping(value = "/tree")
    public R getTree(@RequestParam(value = "organType", required = false) String organType, @RequestParam(value = "organId", required = false) String organId, @RequestParam(value = "deptType", required = false) String deptType) {
        WoopayUser woopayUser = SecurityUtils.getUser();
        if(!StringUtils.equals(woopayUser.getOrganType(), OrganTypeEnum.PLATFORM.getType())){
            organType = woopayUser.getOrganType();
        }
        return R.ok(sysDeptService.selectTree(organType, organId, deptType));
    }

    /**
     * 添加
     *
     * @param sysDept 实体
     * @return success/false
     */
    @SysLog("添加部门")
    @PostMapping
    @PreAuthorize("@pms.hasPermission('sys_dept_add')")
    public R save(@Valid @RequestBody SysDept sysDept) {
        return R.ok(sysDeptService.saveDept(sysDept));
    }

    /**
     * 删除
     *
     * @param id ID
     * @return success/false
     */
    @SysLog("删除部门")
    @DeleteMapping("/{id}")
    @PreAuthorize("@pms.hasPermission('sys_dept_del')")
    public R removeById(@PathVariable Integer id) {
        return R.ok(sysDeptService.removeDeptById(id));
    }

    /**
     * 编辑
     *
     * @param sysDept 实体
     * @return success/false
     */
    @SysLog("编辑部门")
    @PutMapping
    @PreAuthorize("@pms.hasPermission('sys_dept_edit')")
    public R update(@Valid @RequestBody SysDept sysDept) {
        sysDept.setUpdateTime(LocalDateTime.now());
        return R.ok(sysDeptService.updateDeptById(sysDept));
    }

    /**
     * 查收子级列表
     *
     * @return 返回子级
     */
    @GetMapping(value = "/getDescendantList/{deptId}")
    public R getDescendantList(@PathVariable Integer deptId) {
        return R.ok(
                relationService.list(Wrappers.<SysDeptRelation>lambdaQuery().eq(SysDeptRelation::getAncestor, deptId)));
    }

	/**
	 * 内部接口-查询部门信息
	 *
	 * @return
	 */
	@Inner(value = false)
	@PostMapping(value = "/deptInner/query")
	public R<SysDept> getDeptInfo(@Valid @RequestBody SysDeptDto sysDeptDto) {
		log.info("内部接口-查询部门信息入参，{}",sysDeptDto);
		if(StringUtils.isEmpty(sysDeptDto.getOrganId())){
			return R.failed("机构编号不能为空");
		}
		return sysDeptService.getDeptInfo(sysDeptDto);
	}

    /**
     * 查询部门信息
     * @param sysDeptDto
     * @return
     */
    @PostMapping(value = "/query/all")
    public R querySysDepts(@Valid @RequestBody SysDeptDto sysDeptDto) {
        if(StringUtils.isEmpty(sysDeptDto.getOrganId())){
            return R.failed("机构编号不能为空");
        }
        if(StringUtils.isEmpty(sysDeptDto.getName())){
            return R.failed("部门名称不能为空");
        }
        return R.ok(sysDeptService.list(Wrappers.<SysDept>lambdaQuery()
                        .eq(SysDept::getOrganId, sysDeptDto.getOrganId())
                        .eq(SysDept::getName, sysDeptDto.getName())));
    }

	/**
	 * 新增部门
	 *
	 * @return
	 */
	@Inner(value = false)
	@PostMapping(value = "/add")
	public R<SysDept> addDept(@Valid @RequestBody SysDeptDto sysDeptDto) {
		log.info("新增部门信息入参，{}",sysDeptDto);
		SysDept querySysDept = sysDeptService.getOne(Wrappers.<SysDept>lambdaQuery()
				.eq(SysDept::getOrganId, sysDeptDto.getOrganId())
				.eq(SysDept::getDeptType,"01")
				.eq(SysDept::getParentId,"0"));
		if(null != querySysDept){
			log.info("新增关联信息");
			relationService.insertDeptRelation(querySysDept);
		}else{
			SysDept sysDept = new SysDept();
			BeanUtils.copyProperties(sysDeptDto,sysDept);
			sysDeptService.saveDept(sysDept);
			querySysDept = sysDeptService.getOne(Wrappers.<SysDept>lambdaQuery()
					.eq(SysDept::getOrganId, sysDeptDto.getOrganId())
					.eq(SysDept::getDeptType,"01"));
		}
		return R.ok(querySysDept);
	}

}
