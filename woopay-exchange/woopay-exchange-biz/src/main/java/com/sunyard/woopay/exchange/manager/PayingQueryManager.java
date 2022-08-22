package com.sunyard.woopay.exchange.manager;

import com.kuye.chydan.common.core.dto.NewApiRespDto;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.order.dto.req.orderbizinfo.QueryByAppReq;
import com.kuye.chydan.service.order.dto.resp.query.QueryByAppRespDto;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.exchange.dto.order.query.PayQueryByAppReqDto;
import com.sunyard.woopay.exchange.dto.order.query.PayQueryByAppRespDto;
import com.sunyard.woopay.exchange.dto.order.query.PayingQueryOrderReqDto;
import com.sunyard.woopay.exchange.dto.order.query.PayingQueryOrderRespDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author taoye
 * @version 1.0
 * @desc
 * @date 2022/8/16 15:49
 */
@Service
@Slf4j
public class PayingQueryManager {

	@Autowired(required = false)
	private ChydanOrderFeign feign;

	/**
	 * 用户订单列表查询
	 *
	 * @param dto
	 * @return
	 */
	public NewApiRespDto<PayingQueryOrderRespDto> payingQuery(PayingQueryOrderReqDto dto) {

		//入参转化
		com.kuye.chydan.service.order.dto.req.query.PayingQueryOrderReqDto orderReqDto = BeanUtils.copyProperties(dto, com.kuye.chydan.service.order.dto.req.query.PayingQueryOrderReqDto.class);

		// 请求order
		try {
			SingleResponse<com.kuye.chydan.service.order.dto.resp.query.PayingQueryOrderRespDto> response = feign.customerOrderList(orderReqDto, SecurityConstants.FROM_IN);
			PayQueryByAppRespDto respDto = BeanUtils.copyProperties(response, PayQueryByAppRespDto.class);
			return NewApiRespDto.success().build(respDto);
		} catch (Exception e) {
			return NewApiRespDto.fail(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		}
	}


	/**
	 * 支付订单查询—小程序
	 *
	 * @param dto
	 * @return
	 */
	public NewApiRespDto<PayQueryByAppRespDto> queryByApp(PayQueryByAppReqDto dto) {

		//入参转化
		QueryByAppReq queryByAppReq = BeanUtils.copyProperties(dto, QueryByAppReq.class);

		//请求order
		SingleResponse<QueryByAppRespDto> response = feign.payQueryByApp(queryByAppReq, SecurityConstants.FROM_IN);

		if (response.isSuccess()) {
			if (response.getData() != null) {
				PayQueryByAppRespDto respDto = BeanUtils.copyProperties(response.getData(), PayQueryByAppRespDto.class);
				return NewApiRespDto.success().build(respDto);
			}
		}
		// TODO: 2022/8/18  失败的返回待定
		return null;

	}
}
