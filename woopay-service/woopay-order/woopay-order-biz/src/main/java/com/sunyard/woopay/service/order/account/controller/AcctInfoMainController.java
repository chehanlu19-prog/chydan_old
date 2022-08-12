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

package com.sunyard.woopay.service.order.account.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.uidto.AcctInfoMainBookDto;
import com.sunyard.woopay.service.order.account.service.AcctInfoMainService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 账户信息表
 *
 * @author daoq.c
 * @date 2021-11-23 21:25:41
 */
@RestController
@AllArgsConstructor
@RequestMapping("/trans/acctinfomain" )
@Api(value = "acctinfomain", tags = "账户信息表管理")
public class AcctInfoMainController {

    private final AcctInfoMainService acctInfoMainService;


    /**
     * 通过acctNo查询账户信息
     * @param acctNo id
     * @return R
     */
    @ApiOperation(value = "通过acctNo查询", notes = "通过acctNo查询")
    @PostMapping("/getByAcctNo" )
	@Inner(value = false)
//    @PreAuthorize("@pms.hasPermission('account_acctinfomain_view')" )
    public R<AcctInfoMain> getByAcctNo(@RequestParam("acctNo")String acctNo) {
        return R.ok(acctInfoMainService.getById(acctNo));
    }

    /**
     * 新增账户信息表
     * @param acctInfoMain 账户信息表
     * @return R
     */
//    @ApiOperation(value = "新增账户信息表", notes = "新增账户信息表")
//    @SysLog("新增账户信息表" )
//    @PostMapping
//    @PreAuthorize("@pms.hasPermission('account_acctinfomain_add')" )
//    public R save(@RequestBody AcctInfoMain acctInfoMain) {
//        return R.ok(acctInfoMainService.save(acctInfoMain));
//    }

    /**
     * 修改账户信息表
     * @param acctInfoMain 账户信息表
     * @return R
     */
    @ApiOperation(value = "修改账户信息表", notes = "修改账户信息表")
    @SysLog("修改账户信息表" )
    @PostMapping("/updateAcct")
    @PreAuthorize("@pms.hasPermission('account_acctinfomain_edit')" )
    public R updateById(@RequestBody AcctInfoMain acctInfoMain) {
        return R.ok(acctInfoMainService.updateById(acctInfoMain));
    }

    /**
     * 通过id删除账户信息表
     * @param acctNo id
     * @return R
     */
//    @ApiOperation(value = "通过id删除账户信息表", notes = "通过id删除账户信息表")
//    @SysLog("通过id删除账户信息表" )
//    @DeleteMapping("/{acctNo}" )
//    @PreAuthorize("@pms.hasPermission('account_acctinfomain_del')" )
//    public R removeById(@PathVariable String acctNo) {
//        return R.ok(acctInfoMainService.removeById(acctNo));
//    }



	/**
	 * 通过外部用户号查询账户信息表
	 * @param outUserId
	 * @return
	 */
	@ApiOperation(value = "通过外部用户号查询账户信息表", notes = "通过外部用户号查询账户信息表")
	@GetMapping("/queryAcctBanlance/{outUserId}" )
	@PreAuthorize("@pms.hasPermission('queryBanlance_view')" )
	public R queryAcctBanlance(@PathVariable("outUserId" ) String outUserId) {
		return R.ok(acctInfoMainService.queryAcctBanlance(outUserId));
	}

	/**
	 * 分页查询
	 * @param acctInfoMain 账户信息表
	 * @return
	 */
	@ApiOperation(value = "分页查询", notes = "分页查询")
	@PostMapping("/pageInfo" )
//	@PreAuthorize("@pms.hasPermission('account_acctinfomain_view')" )
	public R<Page<AcctInfoMainBookDto>> getAcctInfoMainPage(@RequestParam("size")long size,
								 @RequestParam("total")long total,
								 @RequestParam("current")long current,
								 @RequestBody AcctInfoMainBookDto acctInfoMain) {
		Page page=new Page<>(current,size,total);
		return R.ok(acctInfoMainService.pageListInfo(page, acctInfoMain));
	}

	/**
	 * 电子账户查询
	 * @return R
	 */
	@ApiOperation(value = "通过blngSrcId,blngSrcTp,galleryId查询", notes = "通过blngSrcId,blngSrcTp,galleryId查询")
	@RequestMapping("/findOneAcct" )
	@Inner(value = false)
//    @PreAuthorize("@pms.hasPermission('account_acctinfomain_view')" )
	public R<AcctInfoMain> findOneAcct(@RequestParam("blngSrcId") String blngSrcId, @RequestParam("blngSrcTp") String blngSrcTp, @RequestParam("galleryId") String galleryId,
									   @RequestParam("outUserId") String outUserId) {
		return R.ok(acctInfoMainService.findOne(blngSrcId,blngSrcTp,galleryId,outUserId));
	}

	/**
	 * 电子账户查询
	 * @return R
	 */
	@ApiOperation(value = "新增账户信息", notes = "通过acctNo查询")
	@PostMapping("/saveAcct" )
	@Inner(value = false)
//    @PreAuthorize("@pms.hasPermission('account_acctinfomain_view')" )
	public R saveAcct(@RequestBody AcctInfoMain acctInfoMain) {
		return R.ok(acctInfoMainService.insert(acctInfoMain));
	}


	/**
	 * 电子账户查询
	 * @return R
	 */
	@ApiOperation(value = "删除账户信息", notes = "通过acctNo删除")
	@PostMapping("/removeAcct" )
	@Inner(value = false)
	//    @PreAuthorize("@pms.hasPermission('account_acctinfomain_view')" )
	public R removeAcct(@RequestParam("acctNo") String acctNo) {
		return R.ok(acctInfoMainService.removeById(acctNo));
	}
}
