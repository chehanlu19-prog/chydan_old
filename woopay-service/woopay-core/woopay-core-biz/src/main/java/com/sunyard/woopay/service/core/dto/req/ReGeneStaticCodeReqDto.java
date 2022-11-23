package com.sunyard.woopay.service.core.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description: 重新生成二维码
 * @author: Kevin
 * @create: 2022-01-15 16:04
 */
@Data
@ApiModel(value = "重新生成静态二维码")
public class ReGeneStaticCodeReqDto implements Validate {

	@ApiModelProperty(value = "门店号", required = true)
	@NotNull
	private String storeId;


	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
