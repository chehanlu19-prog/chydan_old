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
public class FunderBorrowApplyRespDto extends ApiRespContentDto {

	@ApiModelProperty(value="是否可分期")
	private String canStage;

	//S-处理成功 F-处理失败
	@ApiModelProperty(value = "借款处理结果")
	private String applyResult;

	@ApiModelProperty(value = "借款结果描述")
	private String applyResultMsg;

}
