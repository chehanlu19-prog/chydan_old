package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.FirstPayResultQueryResponse;
import com.sunyard.woopay.api.response.GalleryOrderRepayResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description: 首款支付结果查询
 * @author: ali.lv
 * @create: 2022/8/16 1:56 下午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FirstPayResultQueryRequest  implements WoopayRequestContent<FirstPayResultQueryResponse> {

	/**
	 * 订单号
	 */
	private String orderId;

	@Override
	public String getTxnCode() {
		return "2022";
	}

	@Override
	public String getUrl() {
		return "/exchange/order/firstpay/result/query";
	}

	@Override
	public Class<FirstPayResultQueryResponse> getResponseClass() {
		return FirstPayResultQueryResponse.class;
	}
}
