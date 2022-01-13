package com.sunyard.woopay.credit.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Value;

/**
 * @description:短信待付款模版
 * @author: ali.lv
 * @create: 2021/12/6 3:01 下午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppletRepayTemplateDto {

	@ApiModelProperty("温馨提示")
	private Object tip;

	@ApiModelProperty("待支付金额")
	private Object repayAmount;

	@ApiModelProperty("商品名称")
	private Object subject;

	@ApiModelProperty("商家名称")
	private Object merchantName;

}
