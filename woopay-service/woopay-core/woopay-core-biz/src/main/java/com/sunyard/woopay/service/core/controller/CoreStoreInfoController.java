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

import cn.hutool.core.io.IoUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kuye.chydan.common.core.dto.v2.WoopayUser;
import com.kuye.chydan.service.core.dto.card.StoreIdDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.excel.annotation.RequestExcel;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.data.entity.CoreStoreInfo;
import com.sunyard.woopay.data.po.StoreExcelVo;
import com.sunyard.woopay.service.core.dto.req.QueryStoreCardDto;
import com.sunyard.woopay.service.core.dto.req.StoreCardDelReqDto;
import com.sunyard.woopay.service.core.dto.req.StoreCardDto;
import com.sunyard.woopay.service.core.entity.StoreExcelPo;
import com.sunyard.woopay.service.core.manager.CoreStoreManager;
import com.sunyard.woopay.service.core.service.CoreBizFileService;
import com.sunyard.woopay.service.core.service.CoreStoreInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

/**
 * 门店信息表
 *
 * @author pigx code generator
 * @date 2022-01-10 14:37:29
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/corestoreinfo" )
@Slf4j
@Api(value = "corestoreinfo", tags = "门店信息表管理")
public class CoreStoreInfoController {

    private final  CoreStoreInfoService coreStoreInfoService;

	private final CoreBizFileService coreBizFileService;

	@Autowired
	private CoreStoreManager coreStoreManager;

    /**
     * 分页查询
     * @param page 分页对象
     * @param coreStoreInfo 门店信息表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('core_corestoreinfo_view')" )
    public R getCoreStoreInfoPage(Page page, CoreStoreInfo coreStoreInfo) {
        return R.ok(coreStoreInfoService.pageInfo(page, coreStoreInfo));
    }


    /**
     * 通过id查询门店信息表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('core_corestoreinfo_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(coreStoreInfoService.getById(id));
    }


	/**
	 * 通过部门编号，获取门店信息
	 * @param deptId
	 * @return
	 */
	@ApiOperation(value = "通过deptId查询", notes = "通过deptId查询")
	@GetMapping("/store/{deptId}" )
	@PreAuthorize("@pms.hasPermission('core_corestoreinfo_view')" )
	public R getBydeptId(@PathVariable("deptId" ) String deptId) {
		return R.ok(coreStoreInfoService.queryStoreInfoListByDeptId(deptId));
	}


	/**
     * 新增门店信息表
     * @param coreStoreInfo 门店信息表
     * @return R
     */
    @ApiOperation(value = "新增门店信息表", notes = "新增门店信息表")
    @SysLog("新增门店信息表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('core_corestoreinfo_add')" )
    public R save(@RequestBody CoreStoreInfo coreStoreInfo) {
        return R.ok(coreStoreInfoService.saveInfo(coreStoreInfo));
    }

    /**
     * 修改门店信息表
     * @param coreStoreInfo 门店信息表
     * @return R
     */
    @ApiOperation(value = "修改门店信息表", notes = "修改门店信息表")
    @SysLog("修改门店信息表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('core_corestoreinfo_edit')" )
    public R updateById(@RequestBody CoreStoreInfo coreStoreInfo) {
        return R.ok(coreStoreInfoService.updateInfo(coreStoreInfo));
    }

    /**
     * 通过id删除门店信息表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除门店信息表", notes = "通过id删除门店信息表")
    @SysLog("通过id删除门店信息表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('core_corestoreinfo_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(coreStoreInfoService.deleteInfo(id));
    }


    /**
     * 导出excel 表格
     * @param coreStoreInfo 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('core_corestoreinfo_export')" )
    public List<CoreStoreInfo> export(CoreStoreInfo coreStoreInfo) {
        return coreStoreInfoService.list(Wrappers.query(coreStoreInfo));
    }

	/**
	 * 导出门店导入模版
	 * @return excel 文件流
	 */
	@GetMapping("/exportTemplate")
	@ApiOperation(value = "下载门店导入模版", notes = "下载门店导入模版")
	public void exportModel(HttpServletResponse response) throws IOException {
		log.info("导出门店导入模版");
		response.setContentType("application/vnd.ms-excel");
		response.setCharacterEncoding("utf-8");
		// 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
		String fileName = URLEncoder.encode("门店批量导入模板", "UTF-8");
		response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
		StoreExcelPo data=buildExcelData();
		List<StoreExcelPo> dataList=new ArrayList<>();
		dataList.add(data);
		EasyExcel.write(response.getOutputStream(), StoreExcelPo.class).sheet("门店批量导入").doWrite(dataList);
	}

	@SneakyThrows
	@GetMapping("/local/{fileName}")
	public void localFile(@PathVariable String fileName, HttpServletResponse response) {
		ClassPathResource resource = new ClassPathResource("file/" + fileName);
		response.setContentType("application/octet-stream; charset=UTF-8");
		IoUtil.copy(resource.getInputStream(), response.getOutputStream());
	}

	/**
	 * 导入门店 easyexcel
	 * @param excelVOList 门店列表
	 * @param bindingResult 错误信息列表
	 * @return R
	 */
	@PostMapping("/import")
//	@PreAuthorize("@pms.hasPermission('sys_log_export')")
	public R importStore(@RequestExcel List<StoreExcelVo> excelVOList, BindingResult bindingResult, @RequestPart("file")MultipartFile file,HttpServletResponse response) throws IOException {
		WoopayUser woopayUser= SecurityUtils.getUser();
		R r= coreStoreInfoService.importStore(excelVOList, bindingResult,woopayUser,file);
		return r;
	}

	/**
	 * 导入门店 easypoi
	 * @param multipartFile 文件
	 * @return R
	 */
	@PostMapping("/upload")
	@ApiOperation(value = "批量导入门店", notes = "批量导入门店")
	public R upload(@RequestParam("file") MultipartFile multipartFile) throws Exception {
		R r=coreStoreInfoService.importStorePoi(multipartFile);
		return r;
	}

	private StoreExcelPo buildExcelData(){
		StoreExcelPo storeExcelVo=new StoreExcelPo();
		storeExcelVo.setStoreId("123456");
		storeExcelVo.setStoreName("模版");
		storeExcelVo.setDeptId("11");
		storeExcelVo.setContactPerson("模版");
		storeExcelVo.setContactPersonPhone("10086");
		storeExcelVo.setStorePhone("10086");
		storeExcelVo.setStoreAddr("中国");
		return storeExcelVo;
	}

	/**
	 * 新增/修改门店卡片信息
	 * @param storeCardDto 门店信息表
	 * @return Rresult
	 */
	@ApiOperation(value = "新增/修改门店卡片信息", notes = "新增/修改门店卡片信息")
	@SysLog("新增/修改门店卡片信息" )
	@PostMapping(value = "/update/card")
	@PreAuthorize("@pms.hasPermission('store_card_update')" )
	public Rresult addStoreCard(@RequestBody StoreCardDto storeCardDto) {
		log.info("新增/修改门店卡片信息入参：{}",storeCardDto);
		Rresult rresult =  coreStoreManager.updateStoreCard(storeCardDto);
		log.info("新增/修改门店卡片信息出参：{}",rresult);
		return rresult;
	}

	/**
	 * 通过id删除门店卡片信息
	 * @param storeCardDelReqDto
	 * @return Rresult
	 */
	@ApiOperation(value = "通过id删除门店卡片信息", notes = "通过id删除门店卡片信息")
	@SysLog("通过id删除门店卡片信息" )
	@PostMapping(value = "/delete/card")
	@PreAuthorize("@pms.hasPermission('store_card_delete')" )
	public Rresult removeStoreCard(@RequestBody StoreCardDelReqDto storeCardDelReqDto) {
		log.info("删除门店卡片信息入参：{}",storeCardDelReqDto);
		Rresult rresult =  coreStoreManager.removeStoreCard(storeCardDelReqDto);
		log.info("删除门店卡片信息出参：{}",rresult);
		return rresult;
	}

	/**
	 * 查询门店卡片信息
	 * @param queryStoreCardDto 门店信息表
	 * @return Rresult
	 */
	@ApiOperation(value = "查询门店卡片信息", notes = "查询门店卡片信息")
	@SysLog("查询门店卡片信息" )
	@PostMapping(value = "/get/card")
	@PreAuthorize("@pms.hasPermission('store_card_get')" )
	public Rresult<Page<CoreStoreInfo>> getStoreCard(@RequestBody QueryStoreCardDto queryStoreCardDto) {
		log.info("查询门店卡片信息入参：{}",queryStoreCardDto);
		Rresult rresult =  coreStoreManager.getStoreCard(queryStoreCardDto);
		log.info("查询门店卡片信息出参：{}",rresult);
		return rresult;
	}

	/**
	 * 批量解除门店与商品库关联
	 */
	@Inner(value = false)
	@ApiOperation(value = "批量解除门店与商品库关联", notes = "批量解除门店与商品库关联")
	@PostMapping(value = "/remove/store/contentLibrary")
	public Rresult removeContentLibrary(@RequestBody StoreIdDto dto) {
		log.info("批量解除门店与商品库关联入参：{}",dto);
		Rresult rresult =  coreStoreManager.removeContentLibrary(dto);
		log.info("批量解除门店与商品库关联出参：{}",rresult);
		return rresult;
	}



}
