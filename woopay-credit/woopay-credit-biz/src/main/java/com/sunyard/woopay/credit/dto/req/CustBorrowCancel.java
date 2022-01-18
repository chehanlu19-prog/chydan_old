package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.credit.dto.resp.ResultRespDto;
import com.sunyard.woopay.credit.sendFunder.FunderRequestContent;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description: 借款申请取消通知
 * @author: zyf
 * @create: 2022/01/18
 **/
@Data
public class CustBorrowCancel implements FunderRequestContent<ResultRespDto> {

	@ApiModelProperty(value="订单号")
	private String orderId;

	@ApiModelProperty(value="保留字段")
	private Object reserved;

	@Override
	public String getTxnCode() {
		return "4013";
	}

	@Override
	public String getUrl() {
		return "/funder/customer/borrow/cancel";
	}

	@Override
	public Class<ResultRespDto> getResponseClass() {
		return null;
	}
}
