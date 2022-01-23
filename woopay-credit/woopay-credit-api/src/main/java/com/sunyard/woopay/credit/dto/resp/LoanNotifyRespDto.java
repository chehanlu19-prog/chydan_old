package com.sunyard.woopay.credit.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description:
 * @author: ali.lv
 * @create: 2021/12/19 9:17 上午
 **/
@Data
public class LoanNotifyRespDto {

	@ApiModelProperty(value = "借据号")
	private String iouId;

	@ApiModelProperty(value = "返回码")
	private String resultCode;

	@ApiModelProperty(value = "返回描述")
	private String resultMsg;
}
