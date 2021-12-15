package com.sunyard.woopay.credit.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @ClassName RuleContent
 * @PACKAGE_NAME: com.sunyard.woopay.credit.dto.req
 * @Description: 分期明细规则内容
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/14 21:13
 * @Version: V1.0
 */
@Data
@ApiModel(value = "分期明细规则内容")
public class RuleContent {

	@ApiModelProperty(value="还款账期 整数")
	private String acctPeriod;

	@ApiModelProperty(value="还款期数 整数")
	private String numOfPayment;

	@ApiModelProperty(value="首付比例 大于0小于1的小数")
	private String downPaymentRatio;
}
