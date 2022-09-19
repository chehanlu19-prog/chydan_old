package com.sunyard.woopay.service.core.dto.req;

import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.annotation.NotContainChinese;
import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @description: DTO
 * @author: jiaB.Jin
 * @create: 2021-11-22 10:41
 **/
@ApiModel(value = "客户信息同步")
@Data
public class CustomerSyncDto implements ApiReqContentDto, Serializable {

	@NotNull
	@NotContainChinese
	@MaxLength(value = 64)
    @ApiModelProperty(value = "客户号", required = true)
    private String customerId;

	@NotNull
	@MaxLength(value = 256)
    @ApiModelProperty(value = "客户姓名",required = true)
    private String customerName;

	@NotNull
	@MaxLength(value = 11)
	@ApiModelProperty(value = "手机号码", required = true)
	private String phoneNumber;

    @ApiModelProperty(value = "客户在woopay小程序的唯一识别号")
    private String unionId;

	@ApiModelProperty(value = "客户在woopay小程序的唯一识别号")
	private String openId;

    @ApiModelProperty(value = "扩展字段")
    private String ext;

    @Override
    public void validateParam() {
		ParamValidateUtils.validate(this);
    }
}
