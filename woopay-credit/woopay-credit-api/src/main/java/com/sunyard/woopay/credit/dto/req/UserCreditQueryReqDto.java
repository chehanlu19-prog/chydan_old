package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description: 用户授信信息查询入参
 * @author: ali.lv
 * @create: 2022/4/28 3:34 下午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "用户授信信息查询")
public class UserCreditQueryReqDto implements ApiReqContentDto {
	@NotNull
	@ApiModelProperty(value = "查询类型")
	private String queryType;

	@NotNull
	@ApiModelProperty(value = "用户号")
	private String userId;

	public static UserCreditQueryReqDto build(String queryType, String userId) {
		return new UserCreditQueryReqDto(queryType, userId);
	}

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
