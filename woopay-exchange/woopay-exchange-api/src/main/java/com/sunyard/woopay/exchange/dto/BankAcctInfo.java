package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.constant.enums.BankAcctTypeEnum;
import com.sunyard.woopay.common.core.exception.ParamValidateIllegalException;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 银行信息
 * @date 2021-05-10 20:03:56
 * @Version 1.0
 */
@Data
@ApiModel(value = "银行账户信息")
public class BankAcctInfo {

	/**
	 * 提现目标银行账号
	 */
	@ApiModelProperty(value = "提现目标银行账号")
	private String bankAcctNo;

	/**
	 * 目标银行账号类型（1-对私银行卡， 2-对公银行账户）
	 */
	@ApiModelProperty(value = "目标银行账号类型（1-对私银行卡， 2-对公银行账户）")
	private String bankAcctType;

	/**
	 * 开户银行联行号
	 */
	@ApiModelProperty(value = "开户银行联行号")
	private String bankBranchCode;

	/**
	 * 开户银行编码
	 */
	@ApiModelProperty(value = "开户银行编码")
	private String bankCode;

	/**
	 * 开户名称
	 */
	@ApiModelProperty(value = "开户名称")
	private String name;

	/**
	 * 银行附言
	 */
	@ApiModelProperty(value = "银行附言")
	private String bankMemo;

	public void vilidate(){
		if(StringUtils.isEmpty(bankAcctNo)){
			throw new ParamValidateMissException(ParamValidateError.BANK_ACCT_NO_NULL_ERROR);
		}
		if(BankAcctTypeEnum.get(bankAcctType) == null){
			throw new ParamValidateIllegalException(ParamValidateError.BANK_ACCT_TYPE_ILL_ERROR);
		}
		if(StringUtils.isEmpty(bankBranchCode)){
			throw new ParamValidateMissException(ParamValidateError.BANK_BRANCH_CODE_NULL_ERROR);
		}
		if(StringUtils.isEmpty(bankCode)){
			throw new ParamValidateMissException(ParamValidateError.BANK_CODE_NULL_ERROR);
		}
		if(StringUtils.isEmpty(name)){
			throw new ParamValidateMissException(ParamValidateError.OPEN_ACCT_NAME_NULL_ERROR);
		}

	}
}
