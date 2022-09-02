package com.sunyard.woopay.exchange.dto.order.create;

import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.annotation.Validated;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.exchange.dto.ScenesInfoDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @version 1.0
 * @Description
 * @Author: lvzhen
 * @Date: 2022/8/26 16:11
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateStaticMerchantReqDto implements ApiReqContentDto {


	@NotNull
	@MaxLength(64)
	private String merchantId;

	@NotNull
	private String merchantName;

	@NotNull
	private String logoUrl;

	/**
	 * 场景信息
	 */
	@ApiModelProperty(value = "场景信息")
	@Validated
	private StaticScenesInfoDto scenesInfo;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);

	}

}
