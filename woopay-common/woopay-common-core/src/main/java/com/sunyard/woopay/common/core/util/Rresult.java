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

package com.sunyard.woopay.common.core.util;

import com.sunyard.woopay.common.core.constant.CommonConstants;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 响应信息主体
 *
 * @param <T>
 * @author woopay
 */
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@ApiModel(value = "响应信息主体")
public class Rresult<T> implements Serializable {

	private static final long serialVersionUID = 1L;

	@Getter
	@Setter
	@ApiModelProperty(value = "返回标记：成功标记=SUCCESS，失败标记=其他错误码")
	private String code;

	@Getter
	@Setter
	@ApiModelProperty(value = "返回信息")
	private String msg;

	@Getter
	@Setter
	@ApiModelProperty(value = "数据")
	private T data;
	/**
	 * 判断服务是否调用成功
	 */
	public boolean isSuccess() {
		if (code.equals("SUCCESS")) {
			return false;
		} else {
			return true;
		}
	}

	/**
	 * 明确服务调用失败（业务失败）
	 *
	 * @return
	 */
	public boolean isFail() {
		if (!code.equals("SUCCESS")) {
			return true;
		} else {
			return false;
		}
	}

	public static <T> Rresult<T> ok() {
		return restResult(null, "SUCCESS", null);
	}

	public static <T> Rresult<T> ok(T data) {
		return restResult(data, "SUCCESS", null);
	}

	public static <T> Rresult<T> ok(T data, String msg) {
		return restResult(data, "SUCCESS", msg);
	}

	public static <T> Rresult<T> failed(String code) {
		return restResult(null, code, null);
	}

	public static <T> Rresult<T> failed(String code,String msg) {
		return restResult(null, code, msg);
	}

	public static <T> Rresult<T> failed(T data,String code) {
		return restResult(data, code, null);
	}

	public static <T> Rresult<T> failed(T data, String code,String msg) {
		return restResult(data, code, msg);
	}

	private static <T> Rresult<T> restResult(T data, String code, String msg) {
		Rresult<T> apiResult = new Rresult<>();
		apiResult.setCode(code);
		apiResult.setData(data);
		apiResult.setMsg(msg);
		return apiResult;
	}

}
