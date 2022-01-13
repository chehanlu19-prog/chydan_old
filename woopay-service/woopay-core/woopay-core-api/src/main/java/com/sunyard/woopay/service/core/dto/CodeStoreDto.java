package com.sunyard.woopay.service.core.dto;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ApiError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @description: 二维码查询Dto
 * @author: hwx
 * @create: 2022/01/10
 **/
@Data
@ApiModel(value = "二维码查询Dto")
public class CodeStoreDto implements ApiReqContentDto, Serializable {
	@NotNull
    @ApiModelProperty(value = "二维码编号")
    private String codeId;

    @Override
    public void validateParam() {
		ParamValidateUtils.validate(this);
    }
}
