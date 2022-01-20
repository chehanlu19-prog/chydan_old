package com.sunyard.woopay.service.core.entity;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "银行卡信息")
public class BankCardPo {
	/**
	 * 银行卡信息
	 */
	@ApiModelProperty(value = "银行编码")
	private String bankID;

	@ApiModelProperty(value = "银行名称")
	private String bankName;

	private String userID;

	@ApiModelProperty(value = "城市")
	private String bankCity;

	@ApiModelProperty(value = "人民银行联行号")
	private String cnapsCode;
	private String branchName;

	@ApiModelProperty(value = "绑定银行流水")
	private String bindingTxSN;

	@ApiModelProperty(value = "卡类型10=借记账户20=贷记账户")
	private String bankCardType;

	@ApiModelProperty(value = "省份")
	private String bankProvince;

	@ApiModelProperty(value = "操作标识10=绑卡20=解绑30=升级")
	private String operationFlag;

	@ApiModelProperty(value = "银行预留手机号")
	private String bankPhoneNumber;

	@ApiModelProperty(value = "账户号码")
	private String bankAccountNumber;

	@ApiModelProperty(value = "账户名称")
	private String bankAccountName;

}
