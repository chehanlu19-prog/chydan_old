package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.QueryRefundOrderRespDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ParamValidateError;
import lombok.Data;

/**
 * @ClassName QueryRefundOrderRequest
 * @PACKAGE_NAME: com.sunyard.woopay.api.request
 * @Description: 退款订单查询请求业务参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/2 19:40
 * @Version: V1.0
 */
@Data
public class QueryRefundOrderRequest implements WoopayRequestContent<QueryRefundOrderRespDto> {

	/**
	 * 外部退款订单号
	 */
	private String outRfndOrdId;

	/**
	 * 平台退款订单号
	 */
	private String rfndOrdId;

	@Override
	public void validateParam() {
		if(StringUtils.isEmpty(outRfndOrdId) && StringUtils.isEmpty(rfndOrdId)){
			throw new ParamValidateMissException(ParamValidateError.OUT_ORDER_ID_AND_ORDER_ID_ERROR);
		}
	}

	@Override
	public String getTxnCode() {
		return "2008";
	}

	@Override
	public String getUrl() {
		return "/exchange/refund/query";
	}

	@Override
	public Class<QueryRefundOrderRespDto> getResponseClass() {
		return QueryRefundOrderRespDto.class;
	}
}
