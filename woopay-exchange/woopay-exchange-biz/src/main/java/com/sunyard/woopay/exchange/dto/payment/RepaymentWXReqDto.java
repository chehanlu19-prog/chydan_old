package com.sunyard.woopay.exchange.dto.payment;

import com.kuye.chydan.service.order.dto.common.DeviceInfo;
import com.sunyard.woopay.common.core.annotation.*;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author hanlu.che
 * @date 2022/8/29 11:24
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RepaymentWXReqDto implements ApiReqContentDto {


	@NotNull
	@MaxLength(32)
	@MinLength(12)
	@Pattern(regexp = Regulars.regEx2)
	@ApiModelProperty(value = "用户ID")
	private String customerId;

	@NotNull
	@MaxLength(32)
	@MinLength(1)
	@Pattern(regexp = Regulars.regEx15)
	@ApiModelProperty(value = "用户OpenId")
	private String openId;

	@NotNull
	@MaxLength(64)
	@MinLength(12)
	@Pattern(regexp = Regulars.regEx2)
	@ApiModelProperty(value = "订单ID")
	private String repayOrderId;

	@NotNull
	@MaxLength(15)
	@MinLength(4)
	@Amount
	@ApiModelProperty(value = "支付金额")
	private String 	payAmount;

	private DeviceInfo deviceInfo;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}

}
