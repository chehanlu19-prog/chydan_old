package com.sunyard.woopay.common.core.dto;

/**
 * @Description 统一请求业务数据基类
 * @Author : diao.w
 * @Date : 2021/1/19 11:10
 * @Version : 1.0
 */
public interface ApiReqContentDto extends Validate {
	@Override
	void validateParam();
}
