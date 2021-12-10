package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description:分期规则内容查询
 * @author: ali.lv
 * @create: 2021/12/9 7:56 下午
 **/
@Data
public class CaclStageRuleReqDto implements ApiReqContentDto {

	@ApiModelProperty("所属源类型")
	private String ruleSourceType;//P 平台 M 商户

	@ApiModelProperty("商户编号")
	private String merchantId;

	@ApiModelProperty("金额")
	private String amt;

	@Override
	public void validateParam() {
		IntoException.isEmpty("所属源类型",ruleSourceType);
		IntoException.isEmpty("金额",amt);
	}
}
