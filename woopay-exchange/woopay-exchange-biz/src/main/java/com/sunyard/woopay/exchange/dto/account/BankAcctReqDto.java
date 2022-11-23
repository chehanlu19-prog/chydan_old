package com.sunyard.woopay.exchange.dto.account;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author taoye
 * @version 1.0
 * @desc
 * @date 2022/7/28 9:58
 */
@Data
public class BankAcctReqDto implements ApiReqContentDto {


	@NotNull
	@ApiModelProperty(value = "支付通道编号")
	private String galleryId;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
