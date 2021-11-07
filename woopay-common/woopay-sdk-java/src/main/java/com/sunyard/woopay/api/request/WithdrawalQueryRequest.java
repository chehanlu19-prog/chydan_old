package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.WithdrawalQueryResponse;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 提现查询接口请求业务参数
 * @date 2021-05-21 09:28:06
 * @Version 1.0
 */
@Data
public class WithdrawalQueryRequest implements WoopayRequestContent<WithdrawalQueryResponse> {

	/**
	 * 业务系统请求订单号
	 */
	private String reqWithdrawalsId;

	/**
	 * 平台记账订单号
	 */
	private String withdrawalsId;

	@Override
	public String getTxnCode() {
		return "TS0015";
	}

	@Override
	public String getUrl() {
		return "/trade/withdrawalQuery";
	}

	@Override
	public Class<WithdrawalQueryResponse> getResponseClass() {
		return WithdrawalQueryResponse.class;
	}

	@Override
	public void validateParam() {

	}
}
