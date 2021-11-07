package com.sunyard.woopay.exchange.controller.inner;


import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.exchange.dto.PayReqDto;
import com.sunyard.woopay.exchange.dto.PayRespDto;
import com.sunyard.woopay.exchange.manager.OrderPayManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping(value = "/pay/")
@RestController
public class InnerOrderPayController {

	@Autowired
	private OrderPayManager orderPayManager;


	/**
	 * 收银台订单支付
	 *
	 * @param reqDto
	 * @return
	 */
	@Inner(value = false)
	@PostMapping( value = "OrderPay.do" )
	public ApiRespDto <PayRespDto > cashierPay(@RequestBody PayReqDto  reqDto ){
		return orderPayManager.pay( reqDto );
	}




}
