package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @description: 生成借据还款计划
 * @author: ali.lv
 * @create: 2021/11/22 2:52 下午
 **/
@Data
@ApiModel("生成借据还款计划")
public class CreatePaymentPlanReqDto implements ApiReqContentDto {

	@ApiModelProperty(value="分期规则编号")
	private String ruleId;

	@ApiModelProperty(value="客户编号")
	private String customerId;

	@ApiModelProperty(value="客户名称")
	private String customerName;

	@ApiModelProperty(value="商户编号")
	private String merchantId;

	@ApiModelProperty(value="商户名称")
	private String merchantName;

	@ApiModelProperty(value="资方编号")
	private String funderId;

	@ApiModelProperty(value="资方名称")
	private String funderName;

	@ApiModelProperty(value="收单通道编号")
	private String galleryId;

	@ApiModelProperty(value="收单通道名称")
	private String galleryName;

	@ApiModelProperty(value="借款日期")
	private String borrowDate;

	@ApiModelProperty(value="付款金额")
	private BigDecimal payAmount;

	@ApiModelProperty(value="币种")
	private String currency;

	@ApiModelProperty(value="放款日期")
	private String loanDate;

	@ApiModelProperty(value="记账状态")
	private String acctStatus;

	@ApiModelProperty(value="支付订单编号")
	private String payOrderNo;

	@ApiModelProperty(value="用途")
	private String use;

	@ApiModelProperty(value="备用字段")
	private String remark;

	@Override
	public void validateParam() {

	}
}
