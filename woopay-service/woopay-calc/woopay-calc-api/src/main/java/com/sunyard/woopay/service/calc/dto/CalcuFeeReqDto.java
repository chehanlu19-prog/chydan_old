package com.sunyard.woopay.service.calc.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author jiy.fang
 * @description
 * @date 2021/12/4 16:34
 */
@ApiModel(value = "计费请求")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class CalcuFeeReqDto {

	@ApiModelProperty(value = "所属源类型",required = true)
	private String blingSrcType;

	@ApiModelProperty(value = "所属源编号",required = true)
	private String blingSrcId;

	@ApiModelProperty(value = "计费类型",required = true)
	private String type;

	@ApiModelProperty(value = "订单金额",required = true)
	private String orderPayAmt;

	@ApiModelProperty(value = "所属通道编号",required = true)
	private String blngGalleryNo;

	@ApiModelProperty(value = "计费类目")
	private String category;

	@ApiModelProperty(value = "拓展字段")
	private String extentionFied;

}
