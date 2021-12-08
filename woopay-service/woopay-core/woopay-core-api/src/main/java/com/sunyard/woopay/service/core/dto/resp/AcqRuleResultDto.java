package com.sunyard.woopay.service.core.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author jiy.fang
 * @description
 * @date 2021/12/8 16:15
 */

@Data
@ApiModel(value = "")
public class AcqRuleResultDto {

	@ApiModelProperty(value="商户编号")
	private String merchantId;

	@ApiModelProperty(value="收单通道编号")
	private String galleryId;

	@ApiModelProperty(value="资金方编号")
	private String funderId;

	@ApiModelProperty(value="标识状态")
	private String flagStatus;

	@ApiModelProperty(value="删除标记")
	private String deletedFlag;

	@ApiModelProperty(value="创建时间")
	private LocalDateTime createdTime;

	@ApiModelProperty(value="更新时间")
	private LocalDateTime updatedTime;
}
