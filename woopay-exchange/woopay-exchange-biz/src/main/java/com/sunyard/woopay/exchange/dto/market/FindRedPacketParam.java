package com.sunyard.woopay.exchange.dto.market;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @version 1.0
 * @Description
 * @Author lvzhen
 * @Date 2023/02/22 11:21:32
 */
@Data
@ApiModel("查询用户")
public class FindRedPacketParam implements ApiReqContentDto {
	@NotNull
	@ApiModelProperty("用户ID")
	private String customerId;


	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
