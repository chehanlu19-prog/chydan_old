package com.sunyard.woopay.service.account.dto.provide;

import lombok.Getter;
import lombok.Setter;

/**
 * 请求数据基类
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Getter
@Setter
public class BaseRespDto {

	/**
	 * 外部账户系统配置
	 */
	protected Object outbackData;

}
