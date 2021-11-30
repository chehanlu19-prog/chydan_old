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
	private String payOrderID;

	@ApiModelProperty(value="资方编号")
	private String funderId;

	@ApiModelProperty(value="放款金额")
	private BigDecimal loanAmt;

	@Override
	public void validateParam() {

	}
}
