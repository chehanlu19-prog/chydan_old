package com.sunyard.woopay.service.core.dto;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ApiError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description: 机构用户查询
 * @author: jiy.fang
 * @create: 2021-12-04 09:37
 **/
@Data
@ApiModel
public class OrgAndCustNameQueryDto {

	@ApiModelProperty(value = "客户号", required = true)
	private String customerId;

	@ApiModelProperty(value = "机构号", required = true)
	private String organId;

}
