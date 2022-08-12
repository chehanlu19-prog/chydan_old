package com.sunyard.woopay.service.core.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description: 客户电子签章申请
 * @Auther: ali.lv
 * @create: 2022/03/28
 */
@Data
@ApiModel
public class CustEsealQueryRespDto {

	@ApiModelProperty("客户名称")
	private String customerName;

	@ApiModelProperty("手机号码")
	private String phoneNumber;

	@ApiModelProperty("身份证号")
	private String idNo;

	@ApiModelProperty("用户账号")
	private String account;

	@ApiModelProperty("下载状态")
	private String downloadStatus;
}

