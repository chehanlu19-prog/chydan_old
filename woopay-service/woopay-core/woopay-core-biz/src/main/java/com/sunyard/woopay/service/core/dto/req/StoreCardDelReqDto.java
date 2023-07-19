package com.sunyard.woopay.service.core.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Description:门店卡片信息
 * User: li.xiang
 * Date:2023/5/4 16:20
 */
@Data
@ApiModel(value = "门店卡片信息")
public class StoreCardDelReqDto implements ApiReqContentDto {

	/**
	 * 门店id
	 */
	@NotNull
	@ApiModelProperty(value="门店id")
	private String id;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
