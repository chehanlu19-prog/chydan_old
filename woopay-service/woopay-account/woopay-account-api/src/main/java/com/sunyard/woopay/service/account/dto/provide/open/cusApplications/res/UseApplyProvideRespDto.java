package com.sunyard.woopay.service.account.dto.provide.open.cusApplications.res;

import com.sunyard.woopay.service.account.dto.provide.AcctValidationParam;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户进件响应
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Getter
@Setter
public class UseApplyProvideRespDto {

    /**
     * 平台进件流水号
     */
    private String applyId;

    /**
     * 账户系统进件流水号
     */
    private String backApplyId;

	/**
	 * 进件状态
	 */
	private String applyStatus;

	/**
	 * 个人用户 ID
	 */
	private String refSysUserId;

	/**
	 * 二级商户 ID
	 */
	private String mchId;

	/**
	 * 账户验证信息
	 */
	private AcctValidationParam acctValidation;

	/**
	 * 审核失败原因
	 */
	private String failedReason;

	/**
	 * 电子账簿账簿号
	 */
	private String refBalanceAcctNo;

	/**
	 * 电子账簿 ID
	 */
	private String refBalanceAcctId;

	/**
	 * 绑定账户 ID
	 */
	private String settleAcctId;

	/**
	 * 自定义参数
	 */
	private String metadata;

}
