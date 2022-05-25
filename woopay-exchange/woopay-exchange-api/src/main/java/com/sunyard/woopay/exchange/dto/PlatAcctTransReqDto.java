package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.Amount;
import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.annotation.RangeLength;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Description:平台账簿划转入参dto
 * User: li.xiang
 * Date:2022/5/24 14:53
 */
@Data
@ApiModel(value = "平台账簿划转请求业务参数")
public class PlatAcctTransReqDto implements ApiReqContentDto {

	@NotNull
	@RangeLength(min = 2, max = 16)
	@ApiModelProperty(value = "所属机构类型")
	private String blngSrcTp;

	@NotNull
	@RangeLength(min = 1, max = 64)
	@ApiModelProperty(value = "所属机构编号")
	private String blngSrcId;

	@NotNull
	@RangeLength(min = 1, max = 64)
	@ApiModelProperty(value = "出账账户号")
	private String acctNo;

	@MaxLength(64)
	@ApiModelProperty(value = "出账账簿号")
	private String bookNo;

	@NotNull
	@RangeLength(min = 2, max = 2)
	@ApiModelProperty(value = "出账账簿类型")
	private String bookType;

	@MaxLength(64)
	@ApiModelProperty(value = "划转账簿号")
	private String transBookNo;

	@NotNull
	@RangeLength(min = 2, max = 2)
	@ApiModelProperty(value = "划转账簿类型")
	private String transBookType;

	@NotNull
	@Amount
	@ApiModelProperty(value = "划转金额")
	private String amount;

	@ApiModelProperty(value = "备注")
	private String remark;

	@NotNull
	@RangeLength(min = 1, max = 32)
	@ApiModelProperty(value = "操作人手机号")
	private String phoneNumber;

	@NotNull
	@RangeLength(min = 6, max = 6)
	@ApiModelProperty(value = "手机短信验证码")
	private String smsCode;


	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
