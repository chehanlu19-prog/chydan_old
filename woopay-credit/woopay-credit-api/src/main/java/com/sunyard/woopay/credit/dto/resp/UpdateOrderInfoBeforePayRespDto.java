package com.sunyard.woopay.credit.dto.resp;

import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description:
 * @Auther: zyf
 * @create: 2022/01/14
 */
@Data
@ApiModel
public class UpdateOrderInfoBeforePayRespDto extends ApiRespContentDto {

	@ApiModelProperty(value="是否可分期")
	private String canStage;

}
