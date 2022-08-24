package com.sunyard.woopay.exchange.controller.outer;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.NewApiReqDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.sign.annotation.NewApiSign;
import com.sunyard.woopay.exchange.dto.FirstPayResultQueryReqDto;
import com.sunyard.woopay.exchange.dto.core.customer.CustomerLoginReqDto;
import com.sunyard.woopay.exchange.dto.core.customer.CustomerLoginResDto;
import com.sunyard.woopay.exchange.dto.order.create.CreatePayOrderReqDto;
import com.sunyard.woopay.exchange.dto.order.create.CreateStaticPayOrderReqDto;
import com.sunyard.woopay.exchange.dto.order.create.CreateUnionPayOrderReqDto;
import com.sunyard.woopay.exchange.manager.CreateOrderManager;
import com.sunyard.woopay.exchange.manager.CustomerLoginManager;
import com.sunyard.woopay.exchange.manager.FirstPayResultQueryManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description:支付接口
 * @author: ali.lv
 * @create: 2022/8/16 3:52 下午
 **/
@Slf4j
@RequestMapping(value = "/exchange/")
@RestController
public class OrderApiController {

	@Autowired
	private FirstPayResultQueryManager firstPayResultQueryManager;

	@Autowired
	private CustomerLoginManager customerLoginManager;


	@Autowired
	private CreateOrderManager createOrderManager;

	/**
	 * 首款支付结果查询
	 *
	 * @param reqDto
	 * @return
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "order/firstpay/result/query")
	public NewApiRespDto<String> FirstPayResultQuery(@RequestBody NewApiReqDto<FirstPayResultQueryReqDto> reqDto) {
		log.info("首款支付结果查询请求参数:{}", JSON.toJSON(reqDto));
		return firstPayResultQueryManager.firstPayResultQuery(reqDto.getContent());
	}


	/**
	 * 线上订单创建
	 *
	 * @param reqDto
	 * @return
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "order/pay/precreate")
	public NewApiRespDto<String> payPrecreate(@RequestBody NewApiReqDto<CreatePayOrderReqDto> reqDto) {
		log.info("线上订单创建请求参数:{}", JSON.toJSON(reqDto));
		return createOrderManager.createOrderOnline(reqDto);
	}

	/**
	 * 线下订单创建
	 *
	 * @param reqDto
	 * @return
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "order/static/precreate")
	public NewApiRespDto<String> staticPrecreate(@RequestBody NewApiReqDto<CreateStaticPayOrderReqDto> reqDto) {
		log.info("线下订单预创建请求参数:{}", JSON.toJSON(reqDto));
		return createOrderManager.createOrderOffline(reqDto);
	}

	/**
	 * 订单创建
	 *
	 * @param reqDto
	 * @return
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "order/pay/unifiedOrder")
	public NewApiRespDto<String> payUnifiedorder(@RequestBody NewApiReqDto<CreateUnionPayOrderReqDto> reqDto) {
		log.info("统一订单创建请求参数:{}", JSON.toJSON(reqDto));
		return createOrderManager.createOrderUnifiedOrder(reqDto);
	}

	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "core/customer/login")
	public NewApiRespDto<CustomerLoginResDto> customerLogin(@RequestBody NewApiReqDto<CustomerLoginReqDto> reqDto) {
		log.info("用户登录请求:{}", JSON.toJSON(reqDto));
		return customerLoginManager.service(reqDto.getContent());
	}

}
