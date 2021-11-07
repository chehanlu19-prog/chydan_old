package com.sunyard.woopay.service.account.dto.provide.open.mchApplications;

import com.sunyard.woopay.service.account.dto.provide.BaseReqDto;
import lombok.Getter;
import lombok.Setter;

/**
 * 二级商户进件结果查询
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Getter
@Setter
public class MchApplyQueryProvideReqDto extends BaseReqDto{

	/**
	 * 平台进件流水号
	 */
	private String applyId;

	/**
	 * 账户系统返回进件流水号
	 */
	private String backApplyId;

}
