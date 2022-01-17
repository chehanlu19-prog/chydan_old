package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 *
 * @Auther: zyf
 * @create: 2022/01/14
 */
@Data
@ApiModel
public class UpdateOrderInfoBeforePayReqDto  implements ApiReqContentDto {

	/**
	 * 订单编号
	 */
	@NotNull
	@ApiModelProperty(value="订单编号")
	private String orderId;

	@NotNull
	@ApiModelProperty(value="是否可分期")
	private String canStage;

	@NotNull
	@ApiModelProperty(value="订单应付金额")
	private BigDecimal orderPayAmt;

	@NotNull
	@ApiModelProperty(value="ip及设备信息")
	private String devcInfo;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}


}
