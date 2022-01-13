package com.sunyard.woopay.credit.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description:短信待付款模版
 * @author: ali.lv
 * @create: 2021/12/6 3:01 下午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MsgRepayTemplateDto {

	@ApiModelProperty("品牌名称")
	private String brandName;

	@ApiModelProperty("支付次数")
	private String payTimes;

	@ApiModelProperty("付款金额")
	private String payAmount;

	@ApiModelProperty("小程序首页Url")
	private String appletUrl;
}
