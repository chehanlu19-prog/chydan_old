package com.sunyard.woopay.service.core.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author jiy.fang
 * @description
 * @date 2021/12/10 10:43
 */
@Data
@ApiModel(value = "内部-支付方式查询")
public class InnerPayMethInfoQueryDto implements Validate {

	@NotNull
	@ApiModelProperty(value = "机构编号")
	private String organId;

	@NotNull
	@ApiModelProperty(value = "通道编号")
	private String galleryId;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
