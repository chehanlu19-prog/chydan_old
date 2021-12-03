package com.sunyard.woopay.service.order.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/12/2
 */
@Data
@ApiModel
public class SplitReqDto {

	@ApiModelProperty(value ="平台编号")
	private String platNo;

	@ApiModelProperty(value ="平台名称")
	private String platName;

	@ApiModelProperty(value ="分账类型")
	private String splitType;

	@ApiModelProperty(value ="分账金额")
	private BigDecimal splitAmt;

	@ApiModelProperty(value ="付款方所属源类型")
	private String pyerSrcTp;

	@ApiModelProperty(value ="收款方所属源类型")
	private String pyeeSrcTp;




}
