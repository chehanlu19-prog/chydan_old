package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.enums.ParamValidateError;
import com.sunyard.woopay.api.response.QueryRepayOrderResponse;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import lombok.Data;

/**
 * @ClassName QueryRepayOrderRequest
 * @PACKAGE_NAME: com.sunyard.woopay.api.request
 * @Description: 还款订单查询请求业务参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/3 17:11
 * @Version: V1.0
 */
@Data
public class QueryRepayOrderRequest implements WoopayRequestContent<QueryRepayOrderResponse> {

	/**
	 * 子外部订单号
	 */
	private String subOutOrdId;

	/**
	 * 平台订单号
	 */
	private String orderId;

	/**
	 * 外部订单号
	 */
	private String outOrderId;

	@Override
	public void validateParam() {
		if(StringUtils.isEmpty(subOutOrdId) && StringUtils.isEmpty(orderId) && StringUtils.isEmpty(orderId)){
			throw new ParamValidateMissException(ParamValidateError.OUT_ORDER_ID_AND_ORDER_ID_ERROR);
		}
	}

	@Override
	public String getTxnCode() {
		return "2005";
	}

	@Override
	public String getUrl() {
		return "/exchange/order/repayment/query";
	}

	@Override
	public Class<QueryRepayOrderResponse> getResponseClass() {
		return QueryRepayOrderResponse.class;
	}
}
