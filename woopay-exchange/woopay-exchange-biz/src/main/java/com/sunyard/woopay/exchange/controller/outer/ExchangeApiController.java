package com.sunyard.woopay.exchange.controller.outer;

import com.sunyard.woopay.common.core.constant.enums.RiskManageTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.TransTypeEnum;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.log.annotation.RiskLog;
import com.sunyard.woopay.common.security.annotation.ApiSign;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.exchange.dto.*;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description
 * @Author : zyf
 * @Date : 2021/11/23 17:23
 * @Version : 1.0
 */
@RequestMapping(value = "/exchange/")
@RestController
public class ExchangeApiController {

	@Autowired
	@Qualifier( value = "precreatePayOrderService" )
	private AbstractCommonReqService precreatePayOrderService;

	@Autowired
	@Qualifier( value = "queryPayOrderService" )
	private AbstractCommonReqService queryPayOrderService;


	/**
	 * 支付订单预创建
	 * @param reqDto
	 * @return
	 */
	//@RiskLog(riskType = RiskManageTypeEnum.BLACKLIST,transType = TransTypeEnum.MergePay,bizSysId = "sourceId",userId = "customerId")
	//@ApiSign
	@Inner(value = false)
	@PostMapping( value = "order/pay/precreate" )
	public ApiRespDto < PayOrderRespDto > precreatePayOrder( @RequestBody ApiReqDto <PrecreatePayOrderReqDto> reqDto ) {
		return precreatePayOrderService.service( reqDto );
	}

	/**
	 * 支付订单查询
	 * @param reqDto
	 * @return
	 */
	@ApiSign
	@Inner(value = false)
	@PostMapping( value = "/order/pay/query" )
	public ApiRespDto < PayOrderRespDto > queryPayOrder( @RequestBody ApiReqDto <QueryPayOrderReqDto> reqDto ) {
		return queryPayOrderService.service( reqDto );
	}














}
