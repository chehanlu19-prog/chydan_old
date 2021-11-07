package com.sunyard.woopay.service.account.dto.provide.open;

import com.sunyard.woopay.service.account.dto.provide.AcctValidationParam;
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
public class MchApplyQueryProvideRespDto extends BaseReqDto{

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
