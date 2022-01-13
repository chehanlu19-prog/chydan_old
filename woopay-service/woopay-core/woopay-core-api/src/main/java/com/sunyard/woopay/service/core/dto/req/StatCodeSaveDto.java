package com.sunyard.woopay.service.core.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "静态码生成")
public class StatCodeSaveDto implements Validate {

	@NotNull
	@ApiModelProperty(value = "机构号", required = true)
	private String organId;

	@ApiModelProperty(value = "门店号", required = false)
	private String storeId;


	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
