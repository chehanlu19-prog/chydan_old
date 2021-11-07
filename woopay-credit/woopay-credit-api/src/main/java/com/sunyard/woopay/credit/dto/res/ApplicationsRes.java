package com.sunyard.woopay.credit.dto.res;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 *
 * @author hongfu
 * @date 2021-03-18 20:21:53
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApplicationsRes {
	/**
	 * 返回进件申请编号
	 */
	private String reqApplyId;
	/**
	 * 进件请求编号
	 */
	private String applyId;
	/**
	 * 进件结果标识
	 */
	private String applyStatus;

	/**
	 * 账户验证信息
	 */
	private Object acctValidation;
}
