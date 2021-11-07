package com.sunyard.woopay.service.account.dto.issue;

import com.sunyard.woopay.common.core.dto.Validate;

/**
 * 请求数据基类
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
public interface BaseReqDto extends Validate {

	@Override
	default void validateParam() {

	}
}
