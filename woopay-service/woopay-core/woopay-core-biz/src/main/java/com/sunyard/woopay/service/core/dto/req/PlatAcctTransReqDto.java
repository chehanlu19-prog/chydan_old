package com.sunyard.woopay.service.core.dto.req;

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

	@ApiModelProperty(value = "所属机构类型")
	private String organType;

	@ApiModelProperty(value = "所属机构编号")
	private String organId;


	@ApiModelProperty(value = "出账账户号")
	private String acctNo;


	@ApiModelProperty(value = "出账账簿号")
	private String bookNo;

	@ApiModelProperty(value = "出账账簿类型")
	private String bookType;

	@ApiModelProperty(value = "划转账簿号")
	private String transBookNo;

	@ApiModelProperty(value = "划转账簿类型")
	private String transBookType;

	@Amount
	@ApiModelProperty(value = "划转金额")
	private String amount;

	@ApiModelProperty(value = "备注")
	private String remark;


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
