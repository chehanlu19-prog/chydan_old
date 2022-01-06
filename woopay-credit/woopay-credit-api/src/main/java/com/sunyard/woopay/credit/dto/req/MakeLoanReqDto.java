package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @description: 发起放款
 * @author: ali.lv
 * @create: 2021/11/22 3:11 下午
 **/
@Data
public class MakeLoanReqDto implements ApiReqContentDto {

	@ApiModelProperty(value="支付订单编号")
	private String payOrderId;

	@ApiModelProperty(value="资方编号")
	private String funderId;

	@ApiModelProperty(value="放款金额")
	private BigDecimal loanAmt;

	/*@ApiModelProperty(value="用户id")
	private String customerId;

	@ApiModelProperty(value="业务渠道")
	private String bizChannel;

	@ApiModelProperty(value="业务场景")
	private String bizScenes;

	@ApiModelProperty(value="ip及其他设备信息")
	private String devcInfo;

	@ApiModelProperty(value="订单信息")
	private String orderInfo;

	@ApiModelProperty(value="借款金额")
	private BigDecimal borrowAmt;

	@ApiModelProperty(value="币种")
	private String currency;

	@ApiModelProperty(value="场景信息")
	private String scenesInfo;

	@ApiModelProperty(value="保留字段")
	private Object reserved;*/


	@Override
	public void validateParam() {

	}
}
