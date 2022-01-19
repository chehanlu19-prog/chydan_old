package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description: 借款申请取消通知
 * @author: zyf
 * @create: 2022/01/18
 **/
@Data
public class CustBorrowCancelReqDto implements ApiReqContentDto {

	@ApiModelProperty(value="订单号")
	private String orderId;

	@Override
	public void validateParam() {
		IntoException.isEmpty("订单号",orderId);
	}
}
