package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.constant.enums.UseDafultBankEnum;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateIllegalException;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author wd
 * @program: woopay
 * @description: 提现接口请求业务参数
 * @date 2021-05-06 10:36:03
 * @Version 1.0
 */
@Data
@ApiModel(value = "提现接口请求业务参数")
public class WithdrawalReqDto implements ApiReqContentDto {

	/**
	 * 提现请求订单号
	 */
	@ApiModelProperty(value="请求订单号")
	private String reqWithdrawalsId;

	/**
	 * 业务系统用户
	 */
	@ApiModelProperty(value="业务系统用户")
	private String bizUsrId;

	/**
	 * 提现金额
	 */
	@ApiModelProperty(value="提现金额")
	private BigDecimal amount;

	/**
	 * 手续费金额
	 */
	@ApiModelProperty(value="手续费金额")
	private BigDecimal feeAmount;

	/**
	 * 业务类型（提现、转账）
	 */
	@ApiModelProperty(value="业务类型（1-提现、2-转账）")
	private String businessType;

	/**
	 * 默认提现到绑定账户
	 */
	@ApiModelProperty(value="是否默认提现到绑定账户 0-是 1-否")
	private String useDafultBank;

	/**
	 * 电子账簿ID
	 */
	@ApiModelProperty(value="电子账簿ID")
	private String balanceId;
	/**
	 * 银行账户信息
	 */
	@ApiModelProperty(value="银行账户信息")
	private BankAcctInfo bankAcctInfo;

	/**
	 * 手机号
	 */
	@ApiModelProperty(value="手机号")
	private String mobileNumber;

	/**
	 * 自定义参数(JSON)
	 */
	@ApiModelProperty(value="自定义参数")
	private String metadata;


	@Override
	public void validateParam() {
		if(StringUtils.isEmpty(reqWithdrawalsId)){
			throw new ParamValidateMissException(ParamValidateError.REQ_WITH_DRAWAL_ID_NULL_ERROR);
		}
		if(StringUtils.isEmpty(bizUsrId)){
			throw new ParamValidateMissException(ParamValidateError.BIZ_USR_ID_NULL_ERROR);
		}
		if(UseDafultBankEnum.get(useDafultBank) == null){
			throw new ParamValidateIllegalException(ParamValidateError.USE_DEFAULT_BANK_ILL_ERROR);
		}
		if(UseDafultBankEnum.NO.getCode().equals(useDafultBank)){
			if(bankAcctInfo == null){
				throw new ParamValidateMissException(ParamValidateError.BANK_ACCT_INFO_NULL_ERROR);
			}
			bankAcctInfo.vilidate();
		}
		if(StringUtils.isEmpty(balanceId)){
			throw new ParamValidateMissException(ParamValidateError.BALANCE_ID_NULL_ERROR);
		}
		if(StringUtils.isEmpty(mobileNumber)){
			throw new ParamValidateMissException(ParamValidateError.MOBILE_NUMBER_NULL_ERROR);
		}

	}
}
