package com.sunyard.woopay.exchange.dto.order.create;

import com.kuye.chydan.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 场景信息
 * @Author : zyf
 * @Date : 2021/11/22 10:51:00
 * @Version : 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "场景信息")
public class StaticScenesInfoDto implements ApiReqContentDto {

	/**
	 * 门店编号
	 */
	@NotNull
	@MaxLength(64)
	@ApiModelProperty(value = "门店编号")
	private String storeId;

	/**
	 * 门店名称
	 */
	@NotNull
	@MaxLength(256)
	@ApiModelProperty(value = "门店名称")
	private String storeName;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}

}
