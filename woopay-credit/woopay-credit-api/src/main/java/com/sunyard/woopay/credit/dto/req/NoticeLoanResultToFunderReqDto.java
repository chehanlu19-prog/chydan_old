package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description: 向资方推送放款结果
 * @author: ali.lv
 * @create: 2021/11/25 5:42 下午
 **/
@Data
public class NoticeLoanResultToFunderReqDto implements ApiReqContentDto {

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

	@ApiModelProperty(value="放款金额")
	private String loanAmt;

	@ApiModelProperty(value="放款结果")
	private String loanResult;

	@Override
	public void validateParam() {

	}
}
