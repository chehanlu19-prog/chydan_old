package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.*;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @Description 静态码订单预创建
 * @Author : hwx
 * @Date : 2022/01/10
 * @Version : 1.0
 */
@Data
@ApiModel(value = "二维码信息查询请求业务参数")
public class QueryCodeStoreDto implements ApiReqContentDto {

    /**
     * 二维码编号
     */
    @NotNull
    @Pattern(regexp = Regulars.regEx2)
    @ApiModelProperty(value = "二维码编号")
    private String codeId;


    @Override
    public void validateParam() {
		ParamValidateUtils.validate(this);

    }

}
