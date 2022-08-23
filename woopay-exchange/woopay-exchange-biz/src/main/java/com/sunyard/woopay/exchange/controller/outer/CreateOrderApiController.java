package com.sunyard.woopay.exchange.controller.outer;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.sign.annotation.NewApiSign;
import com.sunyard.woopay.exchange.dto.PrecreatePayOrderReqDto;
import com.sunyard.woopay.exchange.dto.core.customer.CustomerLoginReqDto;
import com.sunyard.woopay.exchange.dto.core.customer.CustomerLoginResDto;
import com.sunyard.woopay.exchange.dto.order.create.CreatePayOrderReqDto;
import com.sunyard.woopay.exchange.manager.CreateOrderManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @version 1.0
 * @Description
 * @Author: lvzhen
 * @Date: 2022/8/23 9:07
 */
@Slf4j
@RequestMapping(value = "/exchange/order")
@RestController
public class CreateOrderApiController {

	@Autowired
	private CreateOrderManager createOrderManager;


	/**
	 * 线上订单创建
	 *
	 * @param reqDto
	 * @return
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "pay/precreate")
	public NewApiRespDto<String> payPrecreate(@RequestBody ApiReqDto<CreatePayOrderReqDto> reqDto) {
		log.info("支付订单预创建请求参数:{}", JSON.toJSON(reqDto));
		return createOrderManager.createOrderOnline(reqDto);
	}

	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "/core/customer/login")
	public ApiRespDto<CustomerLoginResDto> customerLogin(@RequestBody ApiReqDto<CustomerLoginReqDto> reqDto) {
		log.info("用户登录请求:{}", JSON.toJSON(reqDto));
		return customerLoginManager.service(reqDto.getContent());
	}
}
