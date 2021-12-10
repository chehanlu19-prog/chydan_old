package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.PagingQueryPayOrderResponse;
import lombok.Data;

/**
 * @ClassName PagingQueryPayOrderRequest
 * @PACKAGE_NAME: com.sunyard.woopay.api.request
 * @Description: 用户订单列表查询请求业务参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/5 16:26
 * @Version: V1.0
 */
@Data
public class PagingQueryPayOrderRequest implements WoopayRequestContent<PagingQueryPayOrderResponse> {

	/**
	 * 用户id
	 */
	private String userId;

	/**
	 * 商户号
	 */
	private String merchantId;

	/**
	 * 查询类型
	 */
	private String queryType;

	/**
	 * 当前页数
	 */
	private int pageNo;

	/**
	 * 查询笔数
	 */
	private int pageSize;

	@Override
	public void validateParam() {

	}

	@Override
	public String getTxnCode() {
		return "3003";
	}

	@Override
	public String getUrl() {
		return "/exchange/order/pay/paging/query";
	}

	@Override
	public Class<PagingQueryPayOrderResponse> getResponseClass() {
		return PagingQueryPayOrderResponse.class;
	}
}
