package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description: 借据还款计划查询
 * @author: ali.lv
 * @create: 2021/11/22 1:48 下午
 **/
@Data
@ApiModel(value = "借据还款计划查询")
public class RepaymentPlanReqDto implements ApiReqContentDto {
	@ApiModelProperty(value="客户编号")
	private String customerId;

	@ApiModelProperty(value="订单编号")
	private String orderId;

	@ApiModelProperty(value="借款日期")
	private String borrowDate;

	@ApiModelProperty(value="还款状态")
	private String repayStatus;

	@ApiModelProperty(value="还款计划编号")
	private String repayPlanId;
	@Override
	public void validateParam() {
		if(StringUtils.isEmpty(customerId)){
			throw IntoException.BIZ_USER_ID_NO_DATA;
		}
	}

}
