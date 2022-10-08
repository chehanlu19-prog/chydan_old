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

import com.kuye.chydan.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.exception.*;
import com.sunyard.woopay.common.core.util.enums.ApiRespCode;
import com.sunyard.woopay.common.core.util.enums.ResultCode;
import com.sunyard.woopay.exchange.enums.VersionType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletRequest;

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
	public Object handleException(HttpServletRequest request, Exception e) {
		log.error("未知错误 ex={}", e);
		String version = VersionType.isNewApi(request.getRequestURI());
		if (StringUtils.isNotEmpty(version) && VersionType.VERSION_V11.getCode().equals(version)) {
			NewApiRespDto respDto = NewApiRespDto.fail(ResultCode.FAIL.getCode(), e.getMessage());
			return respDto;
		}
		ApiRespDto resp = ApiRespDto.fail(ApiRespCode.FAIL.getCode(), e.getMessage());
		// TODO 签名
		return resp;
	}

	/**
	 * ParamValidateMissException
	 *
	 * @param e the e
	 * @return R
	 */
	@ExceptionHandler(ParamValidateMissException.class)
	public Object handleParamValidateMissException(HttpServletRequest request, ParamValidateMissException e) {
		log.error("缺少必须参数 ex={}", e.getMessage());

		String version = VersionType.isNewApi(request.getRequestURI());
		if (StringUtils.isNotEmpty(version) && VersionType.VERSION_V11.getCode().equals(version)) {
			NewApiRespDto respDto = NewApiRespDto.fail(ResultCode.MISS_PARAM.getCode(), e.getMessage());
			return respDto;
		}
		ApiRespDto resp = ApiRespDto.fail(ApiRespCode.MISS_PARAM, e);
		// TODO 签名
		return resp;
	}

	/**
	 * ParamValidateIllegalException
	 *
	 * @param e the e
	 * @return R
	 */
	@ExceptionHandler(ParamValidateIllegalException.class)
	public Object handleParamValidateIllegalException(HttpServletRequest request, ParamValidateIllegalException e) {
		log.error("非法参数 ex={}", e.getMessage());

		String version = VersionType.isNewApi(request.getRequestURI());
		if (StringUtils.isNotEmpty(version) && VersionType.VERSION_V11.getCode().equals(version)) {
			NewApiRespDto respDto = NewApiRespDto.fail(ResultCode.ILLEGAL_PARAM.getCode(), e.getMessage());
			return respDto;
		}
		ApiRespDto resp = ApiRespDto.fail(ApiRespCode.ILLEGAL_PARAM, e);
		// TODO 签名
		return resp;
	}

	/**
	 * OrderPayDealException
	 *
	 * @param e the e
	 * @return R
	 */
	@ExceptionHandler({OrderPayDealException.class, BusinessProcessFailException.class})
	public Object handleOrderPayDealException(HttpServletRequest request, OrderPayDealException e) {
		log.error("业务处理失败 ex={}", e.getMessage());
		String version = VersionType.isNewApi(request.getRequestURI());
		if (StringUtils.isNotEmpty(version) && VersionType.VERSION_V11.getCode().equals(version)) {
			NewApiRespDto respDto = NewApiRespDto.fail(ResultCode.DEAL_BIZ_ERROR.getCode(), e.getMessage());
			return respDto;
		}
		ApiRespDto resp = ApiRespDto.fail(ApiRespCode.DEAL_BIZ_ERROR, e);
		// TODO 签名
		return resp;
	}

	/**
	 * BusinessProcessFailException
	 *
	 * @param e the e
	 * @return R
	 */
	@ExceptionHandler(AuthValidateException.class)
	public Object handleAuthValidateException(HttpServletRequest request, AuthValidateException e) {
		log.error("权限不足 ex={}", e.getMessage());
		String version = VersionType.isNewApi(request.getRequestURI());
		if (StringUtils.isNotEmpty(version) && VersionType.VERSION_V11.getCode().equals(version)) {
			NewApiRespDto respDto = NewApiRespDto.fail(ResultCode.AUTH_NOT_ENOUGH.getCode(), ResultCode.AUTH_NOT_ENOUGH.getMsg());
			return respDto;
		}
		ApiRespDto resp = ApiRespDto.fail(ApiRespCode.AUTH_NOT_ENOUGH, e);
		// TODO 签名
		return resp;
	}

	/**
	 * 自定义异常.
	 *
	 * @param e the e
	 * @return R
	 */
	@ExceptionHandler(NewBizException.class)
	public Object NewBizException(HttpServletRequest request, NewBizException e) {
		log.error("自定义异常 ex={}", e);
		String version = VersionType.isNewApi(request.getRequestURI());
		if (StringUtils.isNotEmpty(version) && VersionType.VERSION_V11.getCode().equals(version)) {
			NewApiRespDto respDto = NewApiRespDto.fail(e.getCode(), e.getMsg());
			return respDto;
		}
		ApiRespDto resp = ApiRespDto.fail(e.getCode(), e.getMsg());
		// TODO 签名
		return resp;
	}

}
