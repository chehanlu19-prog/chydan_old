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

import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.order.dto.account.QueryAcctInfoReq;
import com.kuye.chydan.service.order.dto.req.account.AcctInfoBookDto;
import com.kuye.chydan.service.order.dto.req.account.ElecBookCreateReqDto;
import com.kuye.chydan.service.order.feign.ChydanAcctFeign;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.log.annotation.SysLog;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * 电子账簿信息表
 *
 * @author daoq.c
 * @date 2021-11-23 21:25:41
 */
@RestController
@AllArgsConstructor
@RequestMapping("/acctinfoelecbook" )
@Api(value = "acctinfoelecbook", tags = "电子账簿信息表管理")
public class AcctInfoElecBookController {

    @Autowired(required = false)
    private ChydanAcctFeign chydanAcctFeign;

//    private final AcctInfoElecBookService acctInfoElecBookService;
//
//	@Autowired
//	private OpenElecBookManager openElecBookManager;
//
//    /**
//     * 分页查询
//     * @param page 分页对象
//     * @param acctInfoElecBook 电子账簿信息表
//     * @return
//     */
//    @ApiOperation(value = "分页查询", notes = "分页查询")
//    @GetMapping("/page" )
//    @PreAuthorize("@pms.hasPermission('account_acctinfoelecbook_view')" )
//    public R getAcctInfoElecBookPage(Page page, AcctInfoElecBook acctInfoElecBook) {
//        return R.ok(acctInfoElecBookService.page(page, Wrappers.query(acctInfoElecBook)));
//    }
//
    /**
     * 通过id查询电子账簿信息表
     * @param bookNo id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{bookNo}" )
    @PreAuthorize("@pms.hasPermission('account_acctinfoelecbook_view')" )
    public Rresult getById(@PathVariable("bookNo" ) String bookNo) {
        SingleResponse<AcctInfoBookDto> result= chydanAcctFeign.getByBookNo(bookNo, SecurityConstants.FROM_IN);
        return Rresult.ok(result.getData());
    }
//
//    /**
//     * 新增电子账簿信息表
//     * @param acctInfoElecBook 电子账簿信息表
//     * @return R
//     */
//    @ApiOperation(value = "新增电子账簿信息表", notes = "新增电子账簿信息表")
//    @SysLog("新增电子账簿信息表" )
//    @PostMapping
//    @PreAuthorize("@pms.hasPermission('account_acctinfoelecbook_add')" )
//    public R save(@RequestBody AcctInfoElecBook acctInfoElecBook) {
//        return R.ok(acctInfoElecBookService.insert(acctInfoElecBook));
//    }
//
//    /**
//     * 修改电子账簿信息表
//     * @param acctInfoElecBook 电子账簿信息表
//     * @return R
//     */
//    @ApiOperation(value = "修改电子账簿信息表", notes = "修改电子账簿信息表")
//    @SysLog("修改电子账簿信息表" )
//    @PutMapping
//    @PreAuthorize("@pms.hasPermission('account_acctinfoelecbook_edit')" )
//    public R updateById(@RequestBody AcctInfoElecBook acctInfoElecBook) {
//        return R.ok(acctInfoElecBookService.updateById(acctInfoElecBook));
//    }
//
    /**
     * 通过id删除电子账簿信息表
     * @param bookNo id
     * @return R
     */
    @ApiOperation(value = "通过id删除电子账簿信息表", notes = "通过id删除电子账簿信息表")
    @SysLog("通过id删除电子账簿信息表" )
    @DeleteMapping("/{bookNo}" )
    @PreAuthorize("@pms.hasPermission('account_acctinfoelecbook_del')" )
    public Rresult removeById(@PathVariable String bookNo) {
        SingleResponse result=chydanAcctFeign.removeAcctBook(bookNo,SecurityConstants.FROM_IN);
        if(result.isSuccess()){
            return Rresult.ok();
        }else {
            return Rresult.failed("删除失败");
        }
    }


	/**
	 * 电子账簿开通
	 * @param elecBookCreateReqDto
	 * @return
	 */
	@ApiOperation(value = "电子账簿开通", notes = "电子账簿开通")
	@PostMapping("/openBook")
	@PreAuthorize("@pms.hasPermission('account_acctinfoelecbook_open')")
	@SysLog("电子账簿开通")
//	@Inner(value = false)
	public Rresult queryByBookNo(@RequestBody ElecBookCreateReqDto elecBookCreateReqDto) {
        SingleResponse result=chydanAcctFeign.createElecBook(elecBookCreateReqDto,SecurityConstants.FROM_IN);
        if(result.isSuccess()){
            return Rresult.ok(result.getData());
        }else {
            return Rresult.failed(result.getErrCode(),result.getErrMessage());
        }
	}
}
