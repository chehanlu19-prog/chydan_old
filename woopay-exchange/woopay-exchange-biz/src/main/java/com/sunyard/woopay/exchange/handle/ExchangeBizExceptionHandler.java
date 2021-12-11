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

package com.sunyard.woopay.exchange.handle;

import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.exception.*;
import com.sunyard.woopay.common.core.util.enums.ApiRespCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * @author woopay
 * @date 2020-06-29
 */
@Slf4j
@RestController
@RestControllerAdvice
public class ExchangeBizExceptionHandler {

    /**
     * 全局异常.
     *
     * @param e the e
     * @return R
     */
    @ExceptionHandler(Exception.class)
    public ApiRespDto handleException(Exception e) {
        ApiRespDto resp = ApiRespDto.fail(ApiRespCode.FAIL.getCode(), e.getMessage());
        // TODO 签名
        log.error("缺少必须参数 ex={}", e);
        return resp;
    }

    /**
     * ParamValidateMissException
     *
     * @param e the e
     * @return R
     */
    @ExceptionHandler(ParamValidateMissException.class)
    public ApiRespDto handleParamValidateMissException(ParamValidateMissException e) {
        ApiRespDto resp = ApiRespDto.fail(ApiRespCode.MISS_PARAM, e);
        // TODO 签名
        log.error("缺少必须参数 ex={}", e.getMessage());
        return resp;
    }

    /**
     * ParamValidateIllegalException
     *
     * @param e the e
     * @return R
     */
    @ExceptionHandler(ParamValidateIllegalException.class)
    public ApiRespDto handleParamValidateIllegalException(ParamValidateIllegalException e) {
        ApiRespDto resp = ApiRespDto.fail(ApiRespCode.ILLEGAL_PARAM, e);
        // TODO 签名
        log.error("非法参数 ex={}", e.getMessage());
        return resp;
    }

    /**
     * OrderPayDealException
     *
     * @param e the e
     * @return R
     */
    @ExceptionHandler(OrderPayDealException.class)
    public ApiRespDto handleOrderPayDealException(OrderPayDealException e) {
        ApiRespDto resp = ApiRespDto.fail(ApiRespCode.DEAL_BIZ_ERROR, e);
        // TODO 签名
        log.error("业务处理失败 ex={}", e.getMessage());
        return resp;
    }

    /**
     * BusinessProcessFailException
     *
     * @param e the e
     * @return R
     */
    @ExceptionHandler(BusinessProcessFailException.class)
    public ApiRespDto handleBusinessProcessFailException(BusinessProcessFailException e) {
        ApiRespDto resp = ApiRespDto.fail(ApiRespCode.DEAL_BIZ_ERROR, e);
        // TODO 签名
        log.error("业务处理失败 ex={}", e.getMessage());
        return resp;
    }

    /**
     * BusinessProcessFailException
     *
     * @param e the e
     * @return R
     */
    @ExceptionHandler(AuthValidateException.class)
    public ApiRespDto handleAuthValidateException(AuthValidateException e) {
        ApiRespDto resp = ApiRespDto.fail(ApiRespCode.AUTH_NOT_ENOUGH, e);
        // TODO 签名
        log.error("权限不足 ex={}", e.getMessage());
        return resp;
    }
}
