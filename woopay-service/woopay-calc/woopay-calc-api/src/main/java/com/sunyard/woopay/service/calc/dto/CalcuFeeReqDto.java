/*
package com.sunyard.woopay.service.calc.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

*/
/**
 * @author jiy.fang
 * @description
 * @date 2021/12/4 16:34
 *//*

@ApiModel(value = "计费请求")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class CalcuFeeReqDto {

	@ApiModelProperty(value = "所属源类型 01-平台 02-商户 03-资方",required = true)
	private String blingSrcType;

	@ApiModelProperty(value = "所属源编号",required = true)
	private String blingSrcId;

	@ApiModelProperty(value = "计费类型 01-平台服务费 02-退款备付金 03-通道手续费 04-提现手续费",required = true)
	private String type;

	@ApiModelProperty(value = "支付方式编号")
	private String payMethId;

	@ApiModelProperty(value = "支付产品类型 01-app 02-小程序 03-H5")
	private String payChannel;

	@ApiModelProperty(value = "订单金额",required = true)
	private String orderPayAmt;

	@ApiModelProperty(value = "所属通道编号")
	private String blngGalleryNo;

	@ApiModelProperty(value = "计费类目")
	private String category;

}
*/
