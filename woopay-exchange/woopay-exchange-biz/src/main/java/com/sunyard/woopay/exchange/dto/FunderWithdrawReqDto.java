package com.sunyard.woopay.exchange.dto;

import com.kuye.chydan.api.common.util.ParamValidateUtils;
import com.kuye.chydan.common.core.annotation.*;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Description:资方提现请求参数dto
 * User: li.xiang
 * Date:2022/7/27 11:28
 */
@Data
@ApiModel
public class FunderWithdrawReqDto implements ApiReqContentDto {

	/**
	 * 外部提现订单号
	 */
	@NotNull
	@MaxLength(64)
	@NotContainChinese
	@NotContainSpecialChar
	@ApiModelProperty(value = "外部提现订单号")
	private String outOrderId;

	/**
	 * 账户编号
	 */
	@NotNull
	@MaxLength(64)
	@ApiModelProperty(value = "账户编号")
	private String acctId;

	/**
	 * 账簿类型
	 */
	@NotNull
	@MaxLength(64)
	@ApiModelProperty(value = "账簿类型")
	private String bookType;

	/**
	 * 提现金额
	 */
	@NotNull
	@Amount
	@ApiModelProperty(value = "提现金额")
	private String amount;

	/**
	 * 银行收款账户编号
	 */
	@NotNull
	@MaxLength(64)
	@ApiModelProperty(value = "银行账户绑定编号")
	private String bankAcctId;

	/**
	 * 提现方式
	 */
	@NotNull
	@RangeValues({"0", "1"})
	@ApiModelProperty(value = "提现方式:0-快速到账 1-普通到账")
	private String withdrawType;

	/**
	 * 操作者编号
	 */
	@NotNull
	@MaxLength(64)
	@NotContainChinese
	@ApiModelProperty(value = "操作者编号")
	private String operatorId;

	/**
	 * 操作者名称
	 */
	@NotNull
	@MaxLength(32)
	@ApiModelProperty(value = "操作者名称")
	private String operatorName;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
