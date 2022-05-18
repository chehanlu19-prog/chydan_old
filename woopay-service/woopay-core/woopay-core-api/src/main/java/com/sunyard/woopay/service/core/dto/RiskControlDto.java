package com.sunyard.woopay.service.core.dto;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @description: 支用检查Dto
 * @author: ali.lv
 * @create: 2022-03-03 14:07
 **/
@Data
@ApiModel(value = "支用检查Dto")
public class RiskControlDto implements ApiReqContentDto, Serializable {

	/**
	 * 00 全额付
	 * 01 四次付
	 */
	@NotNull
	@ApiModelProperty(value = "订单类型")
	private String orderType;

	@NotNull
    @ApiModelProperty(value = "用户号")
    private String userId;

	@NotNull
    @ApiModelProperty(value = "订单号")
    private String orderId;

	@NotNull
	@ApiModelProperty(value = "设备信息")
	private DevcInfo devcInfo;

    @Override
    public void validateParam() {
		ParamValidateUtils.validate(this);
    }
}
