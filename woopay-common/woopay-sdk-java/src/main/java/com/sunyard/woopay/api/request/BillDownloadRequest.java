package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.BillDownloadResponse;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 对账单下载请求参数
 * @date 2021-06-07 11:27:52
 * @Version 1.0
 */
@Data
public class BillDownloadRequest implements WoopayRequestContent<BillDownloadResponse> {

	/**
	 * 账单类型
	 * alipayBill-支付宝支付对账单
	 * wxpayBill-微信支付对账单
	 * acctBill-账户系统对账单
	 */
	private String billType;

	/**
	 * 对账日期 YYYYMMDD
	 */
	private String boaDate;

	@Override
	public String getTxnCode() {
		return "TS0013";
	}

	@Override
	public String getUrl() {
		return "/trade/bill/download";
	}

	@Override
	public Class<BillDownloadResponse> getResponseClass() {
		return BillDownloadResponse.class;
	}

	@Override
	public void validateParam() {

	}
}
