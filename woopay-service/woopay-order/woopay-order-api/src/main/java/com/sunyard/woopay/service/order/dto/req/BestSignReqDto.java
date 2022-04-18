package com.sunyard.woopay.service.order.dto.req;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description: 请求上上签dto
 * @Auther: ali.lv
 * @create: 2022/03/28
 */
@Data
@ApiModel
public class BestSignReqDto implements BaseReqContentDto {

	@NotNull
	@ApiModelProperty("请求Url")
	private String requestUrl;

	@NotNull
	@ApiModelProperty("请求报文")
	private JSONObject requestBody;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
