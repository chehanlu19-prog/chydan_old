package com.sunyard.woopay.service.core.dto;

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
 * @description: 客户人脸识别Dto
 * @author: jiaB.Jin
 * @create: 2021-11-22 11:15
 **/

@Data
@ApiModel(value = "客户人脸识别Dto")
public class CustomerFaceDto implements ApiReqContentDto, Serializable {

	@NotNull
	@MaxLength(value = 64)
	@NotContainChinese
    @ApiModelProperty(value = "客户号", required = true)
    private String customerId;


    @ApiModelProperty(value = "人脸信息",required = true)
    private String faceInfo;


    @ApiModelProperty(value = "E证通token",required = true)
    private String eidToken;

    @ApiModelProperty(value = "0：全部；1：文本类；2：身份证信息；3：最佳截图信息）",required = true)
    private String infoType;

    @ApiModelProperty(value = "从活体视频中截取一定张数的最佳帧。默认为0，最大为3，超出3的最多只给3张。",required = true)
    private Long bestFramesCount;

    @Override
    public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
