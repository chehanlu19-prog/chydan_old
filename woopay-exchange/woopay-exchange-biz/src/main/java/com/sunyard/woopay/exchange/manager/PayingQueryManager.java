package com.sunyard.woopay.exchange.manager;

import com.kuye.chydan.common.core.dto.NewApiRespDto;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.order.feign.WoopayOrderFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.util.BeanUtils;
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
	private WoopayOrderFeign feign;

	public NewApiRespDto<PayingQueryOrderRespDto> payingQuery(PayingQueryOrderReqDto dto) {

		//入参转化
		com.kuye.chydan.service.order.dto.req.query.PayingQueryOrderReqDto orderReqDto = BeanUtils.copyProperties(dto, com.kuye.chydan.service.order.dto.req.query.PayingQueryOrderReqDto.class);

		// 请求order
		try {
			SingleResponse singleResponse = feign.customerOrderList(orderReqDto, SecurityConstants.FROM_IN);
			return NewApiRespDto.success().build((PayingQueryOrderRespDto)singleResponse.getData());

		} catch (Exception e) {
			return NewApiRespDto.fail(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		}
	}

}
