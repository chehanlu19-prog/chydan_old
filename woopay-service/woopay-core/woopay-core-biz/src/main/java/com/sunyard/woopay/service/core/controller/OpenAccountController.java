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

import com.kuye.chydan.common.core.constant.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.core.dto.req.BindBankCardConfirmReqDto;
import com.sunyard.woopay.service.core.dto.req.BindBankCardReqDto;
import com.sunyard.woopay.service.core.dto.req.ImageFileCollectReqDto;
import com.sunyard.woopay.service.core.dto.req.OpenAccountReqDto;
import com.sunyard.woopay.service.core.dto.req.UserIncomeApplyReqDto;
import com.sunyard.woopay.service.core.dto.req.UserSignApplyReqDto;
import com.sunyard.woopay.service.core.manager.OpenApplyManager;
import com.sunyard.woopay.service.core.manager.OpenBindCardManager;
import com.sunyard.woopay.service.core.manager.OpenImageFileManager;
import com.sunyard.woopay.service.core.manager.OpenIncomeManager;
import com.sunyard.woopay.service.core.manager.OpenRetryImageFileManager;
import com.sunyard.woopay.service.core.manager.OpenSignApplyManager;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * 开通账户
 *
 * @author daoq.c
 * @date 2021-11-23 21:23:16
 */
@RestController
@AllArgsConstructor
@RequestMapping("/open" )
@Api(value = "open", tags = "开通账户")
public class OpenAccountController {

    @Autowired
    private OpenBindCardManager openBindCardManager;

    @Autowired
    private OpenSignApplyManager openSignApplyManager;

    @Autowired
    private OpenIncomeManager openIncomeManager;

    @Autowired
    private OpenApplyManager openApplyManager;

    @Autowired
    private OpenImageFileManager openImageFileManager;

    @Autowired
    private OpenRetryImageFileManager openRetryImageFileManager;

    /**
     * 影印件采集上传
     * @param imageFileCollectReqDto
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "影印件采集上传", notes = "影印件采集上传")
    @PostMapping("/account/imageFile/upload" )
    public R imageFileCollect(@RequestBody ImageFileCollectReqDto imageFileCollectReqDto) {
        return openImageFileManager.imageFileCollectHandler(imageFileCollectReqDto);
    }

    /**
     * 影印件补发
     * @param imageFileCollectReqDto
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "补发影印件采集上传", notes = "补发影印件采集上传")
    @PostMapping("/account/imageFile/upload/retry" )
    public R retryImageFileCollect(@RequestBody ImageFileCollectReqDto imageFileCollectReqDto) {
        return openRetryImageFileManager.retryImageFileCollectHandler(imageFileCollectReqDto);
    }

    /**
     * 绑卡
     * @param bindBankCardReqDto
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "绑定银行卡", notes = "绑定银行卡")
    @PostMapping("/account/bindBankCard" )
    public R bindBankCard(@RequestBody BindBankCardReqDto bindBankCardReqDto) {
        return openBindCardManager.bindBankCardHandler(bindBankCardReqDto);
    }

    /**
     * 绑卡确认
     * @param bindBankCardConfirmReqDto
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "绑定银行卡确认", notes = "绑定银行卡确认")
    @PostMapping("/account/bindBankCard/confirm" )
    public R bindBankCardConfirm(@RequestBody BindBankCardConfirmReqDto bindBankCardConfirmReqDto) {
        return openBindCardManager.bindBankCardConfirmHandler(bindBankCardConfirmReqDto);
    }

    /**
     * 开户申请
     * @param openAccountReqDto
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "开户申请", notes = "开户申请")
    @PostMapping("/account/apply" )
    public R openApply(@RequestBody OpenAccountReqDto openAccountReqDto) {
        return openApplyManager.openAccountHandler(openAccountReqDto);
    }

    /**
     * 签约申请
     * @param userSignApplyReqDto
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "签约申请", notes = "签约申请")
    @PostMapping("/sign/apply" )
    public R signApply(@RequestBody UserSignApplyReqDto userSignApplyReqDto) {
        return openSignApplyManager.signApplyHandler(userSignApplyReqDto);
    }

    /**
     * 进件申请
     * @param userIncomeApplyReqDto
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "进件申请", notes = "进件申请")
    @PostMapping("/income/apply" )
    public R intoPiece(@RequestBody UserIncomeApplyReqDto userIncomeApplyReqDto) {
        return openIncomeManager.incomeApplyHandler(userIncomeApplyReqDto);
    }

}
